# import requests
# import json
#
# # 基础URL
# BASE_URL = "http://localhost:5000"
#
#
# def start_new_chat(user_id="user_123"):
#     """开始新的对话"""
#     url = f"{BASE_URL}/new_chat"
#     payload = {"user_id": user_id}
#     response = requests.post(url, json=payload)
#     return response.json()
#
#
# def send_message(user_id="user_123", message=""):
#     """发送消息并获取回复"""
#     url = f"{BASE_URL}/chat"
#     payload = {
#         "user_id": user_id,
#         "message": message
#     }
#     response = requests.post(url, json=payload)
#     return response.json()
#
#
# # 使用示例
# if __name__ == "__main__":
#     # 开始新的对话
#     print("开始新的对话:")
#     print(start_new_chat())
#
#     # 第一次对话
#     print("\n第一次对话:")
#     response = send_message(message="你好，你现在是简历大师，这是我的个人情况：前端，react/vue，css 基础一般，js 基础扎实，了解网络请求、浏览器渲染原理、计网和 xss 脚本攻击等基础知识。熟悉 webpack 等打包工具的原理和配置，了解 Vite 的构建过程和底层源码， 参与过组件库开发和低代码平台开发，计划学习 vue 和 react 源码，算法是薄弱项，没有参与过大型项目的开发，了解微前端的概念和大致现状、方案。 理想职位 web 前端工程师，月薪 20k，城市北上广深杭。")
#     print("AI回复:", response["reply"])
#
#     # 连续对话（会记住上下文）
#     print("\n第二次对话:")
#     response = send_message(message="你能做什么？")
#     print("AI回复:", response["reply"])
#
#     # 开始新的对话（清除历史）
#     print("\n开始新的对话:")
#     print(start_new_chat())
#
#     # 新对话中的问题（没有之前的上下文）
#     print("\n新对话中的问题:")
#     response = send_message(message="我们刚才聊了什么？")
#     print("AI回复:", response["reply"])

"""简单示例：调用新的 /grade 判题接口并打印结果。"""

import json
from pprint import pprint

import requests


BASE_URL = "http://localhost:5001"


def build_demo_payload():
    """构造包含选择题、填空题、简答题的示例数据"""
    return {
        "questions": [
            {
                "id": "q1",
                "type": "single_choice",
                "question": "下列哪个选项是 Python 的列表？",
                "score": 2,
                "correct_answer": "B",
                "user_answer": "c"
            },
            {
                "id": "q2",
                "type": "fill_blank",
                "question": "Python 中用于定义函数的关键字有两个空，请写出它们。",
                "score": 3,
                "correct_answer": ["def", "return"],
                "user_answer": ["return", "de"]
            },
            {
                "id": "q3",
                "type": "short_answer",
                "question": "简述列表推导式的优势。",
                "score": 5,
                "correct_answer": ["语法简洁", "可读性好", "执行效率高"],
                "user_answer": "写一行表达式就能生成列表，代码更短也更好维护"
            }
        ]
    }


def call_grade_api(payload):
    response = requests.post(f"{BASE_URL}/grade", json=payload, timeout=60)
    response.raise_for_status()
    return response.json()


def main():
    payload = build_demo_payload()
    print("发送的判题数据:\n")
    print(json.dumps(payload, ensure_ascii=False, indent=2))
    print("\n判题结果:\n")
    try:
        result = call_grade_api(payload)
        pprint(result)
    except requests.RequestException as exc:
        print(f"请求失败: {exc}")


if __name__ == "__main__":
    main()