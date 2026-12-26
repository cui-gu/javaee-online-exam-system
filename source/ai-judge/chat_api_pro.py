# encoding:UTF-8
import json
import os
import re
from typing import Any, Dict, List

import requests
from flask import Flask, request, jsonify
from flask_cors import CORS

app = Flask(__name__)
CORS(app)

# 从环境变量读取密钥，避免把 API Key 提交到仓库
# Windows PowerShell:  $env:SPARK_API_KEY="Bearer your_key"
# Linux/macOS:         export SPARK_API_KEY="Bearer your_key"
_raw_key = os.environ.get("SPARK_API_KEY", "").strip()
if _raw_key and not _raw_key.lower().startswith("bearer "):
    _raw_key = f"Bearer {_raw_key}"
API_KEY = _raw_key
API_URL = os.environ.get(
    "SPARK_API_URL",
    "https://spark-api-open.xf-yun.com/v1/chat/completions",
)


def call_spark(messages: List[Dict[str, str]], timeout: int = 60) -> str:
    if not API_KEY:
        raise RuntimeError(
            "未配置 SPARK_API_KEY 环境变量，请先设置讯飞星火 API Key 后再启动判题服务"
        )
    headers = {
        'Authorization': API_KEY,
        'content-type': "application/json"
    }
    body = {
        "model": "4.0Ultra",
        "user": "judge_bot",
        "messages": messages,
        "stream": False
    }

    response = requests.post(url=API_URL, json=body, headers=headers, timeout=timeout)
    response.raise_for_status()
    data = response.json()
    return data['choices'][0]['message']['content'] if data.get('choices') else ""


def parse_json_response(text: str) -> Dict[str, Any]:
    if not text:
        return {}

    text = text.strip()
    fence_match = re.search(r"```(?:json)?\s*([\s\S]*?)\s*```", text)
    if fence_match:
        text = fence_match.group(1).strip()

    try:
        return json.loads(text)
    except json.JSONDecodeError:
        brace_match = re.search(r"\{[\s\S]*\}", text)
        if brace_match:
            try:
                return json.loads(brace_match.group())
            except json.JSONDecodeError:
                pass

    return {}


def ensure_list(value: Any) -> List[str]:
    if value is None:
        return []
    if isinstance(value, list):
        return [str(item).strip() for item in value if str(item).strip()]
    if isinstance(value, str):
        cleaned = value.strip()
        if not cleaned:
            return []
        parts = re.split(r"[;,；，\s]+", cleaned)
        if len(parts) == 1 and parts[0].isalpha():
            return list(parts[0].upper())
        return [part.strip() for part in parts if part.strip()]
    return [str(value).strip()]


def normalize_choice_answers(answer: Any) -> List[str]:
    return [item.upper() for item in ensure_list(answer)]


def grade_choice(question: Dict[str, Any]) -> Dict[str, Any]:
    score = question.get('score', 1)
    correct_answers = normalize_choice_answers(question.get('correct_answer'))
    user_answers = normalize_choice_answers(question.get('user_answer'))

    is_correct = bool(correct_answers) and sorted(correct_answers) == sorted(user_answers)
    obtained_score = score if is_correct else 0

    return {
        'id': question.get('id'),
        'type': question.get('type'),
        'is_correct': is_correct,
        'score': obtained_score,
        'max_score': score,
        'reason': '选项完全匹配' if is_correct else '选择题答案不匹配'
    }


def build_subjective_messages(question: Dict[str, Any]) -> List[Dict[str, str]]:
    question_body = question.get('question') or question.get('stem', '')
    correct_answer = question.get('correct_answer')
    user_answer = question.get('user_answer')
    q_type = question.get('type', 'short_answer')
    score = question.get('score', 1)

    instructions = (
        "你是一名严格但公平的阅卷老师，需要根据题干、标准答案和学生答案进行判分。"
        "\n- 填空题允许答案顺序不同，只要语义一致即视为正确。"
        "\n- 简答题关注关键要点，表达接近或同义也应判定正确。"
        "\n- 如答案部分正确，可给出0/1以外的评分，但不超过题目满分。"
        "\n- 请输出JSON，格式为:"
        "\n  {\n    \"is_correct\": true/false,"
        "\n    \"score\": number,"
        "\n    \"reason\": \"简要说明\","
        "\n    \"missing_points\": [\"未覆盖要点\"]\n  }"
        "\n- 不要输出多余文本。"
    )

    user_prompt = {
        "role": "user",
        "content": (
            f"题目类型: {q_type}\n"
            f"题干: {question_body}\n"
            f"满分: {score}\n"
            f"标准答案: {json.dumps(correct_answer, ensure_ascii=False)}\n"
            f"学生答案: {json.dumps(user_answer, ensure_ascii=False)}"
        )
    }

    return [
        {"role": "system", "content": instructions},
        user_prompt
    ]


def grade_subjective(question: Dict[str, Any]) -> Dict[str, Any]:
    score = question.get('score', 1)
    try:
        raw_text = call_spark(build_subjective_messages(question))
        parsed = parse_json_response(raw_text)
    except Exception as exc:  # noqa: BLE001
        return {
            'id': question.get('id'),
            'type': question.get('type'),
            'is_correct': False,
            'score': 0,
            'max_score': score,
            'reason': f'判题接口请求失败: {exc}',
            'raw_ai_output': None
        }

    if not parsed:
        return {
            'id': question.get('id'),
            'type': question.get('type'),
            'is_correct': False,
            'score': 0,
            'max_score': score,
            'reason': 'AI 返回格式无法解析',
            'raw_ai_output': raw_text
        }

    obtained_score = float(parsed.get('score', 0))
    obtained_score = max(0.0, min(obtained_score, score))
    is_correct = bool(parsed.get('is_correct'))

    return {
        'id': question.get('id'),
        'type': question.get('type'),
        'is_correct': is_correct,
        'score': obtained_score,
        'max_score': score,
        'reason': parsed.get('reason', ''),
        'missing_points': parsed.get('missing_points', []),
        'raw_ai_output': parsed
    }


def grade_question(question: Dict[str, Any]) -> Dict[str, Any]:
    q_type = (question.get('type') or '').lower()
    if q_type in {'choice', 'single_choice', 'multiple_choice'}:
        return grade_choice(question)
    return grade_subjective(question)


@app.route('/grade', methods=['POST'])
def grade():
    data = request.get_json(silent=True) or {}
    questions = data.get('questions')

    if not isinstance(questions, list) or not questions:
        return jsonify({'error': 'questions 字段不能为空且必须是数组'}), 400

    results = []
    total_score = 0.0
    max_score = 0.0

    for question in questions:
        result = grade_question(question)
        results.append(result)
        total_score += result.get('score', 0)
        max_score += result.get('max_score', 0)

    return jsonify({
        'results': results,
        'total_score': total_score,
        'max_score': max_score,
        'accuracy': (total_score / max_score) if max_score else 0
    })


@app.route('/ping', methods=['GET'])
def ping():
    return jsonify({'status': 'ok'})


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5001, debug=True)