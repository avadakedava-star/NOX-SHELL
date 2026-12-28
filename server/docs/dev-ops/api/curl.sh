curl "${MODEL_BASE_URL}/v1/chat/completions" -H "Content-Type: application/json" -H "Authorization: Bearer ${MODEL_API_KEY}" -d '{
  "model": "gpt-4o",
  "messages": [
    {
      "role": "user",
      "content": "1+1"
    }
  ]
}'