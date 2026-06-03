from flask import Flask, jsonify, request

app = Flask(__name__)

@app.post("/predict-tags")
def predict_tags():
    text = (request.json or {}).get("text", "").lower()
    tags = []
    rules = {
        "java": ["java", "spring", "jpa"],
        "spring-boot": ["spring", "controller", "repository"],
        "python": ["python", "flask", "pandas"],
        "ai": ["ai", "model", "sentiment", "recommendation"],
        "react": ["react", "jsx", "router"]
    }
    for tag, words in rules.items():
        if any(word in text for word in words):
            tags.append(tag)
    return jsonify({"tags": tags})

if __name__ == "__main__":
    app.run(port=5000)
