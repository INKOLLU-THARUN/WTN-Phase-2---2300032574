# Prompt Regression Testing

A prompt version is an explicit configuration or prompt template tested against the same cases. `POST /ai/evaluation/prompts/test` returns pass/fail and average score. `POST /ai/evaluation/prompts/compare` compares two versions and reports the higher average.

Quality degradation is detected by lower pass count or average score. The implementation uses actual case responses and does not fabricate test outcomes.
