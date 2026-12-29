# GenAI Evaluation

GenAI evaluation measures whether generated text is relevant, complete, clear, instruction-following, and consistent with supplied information. It is needed because fluent output can still be wrong or unrelated.

## Rule-based mode
The default mode uses deterministic token overlap and structural heuristics. It produces scores on a 0-100 scale. Relevance and factual consistency are limited token-overlap measures, not proof of factuality or hallucination detection.

## LLM-as-a-judge
LLM-as-a-judge is optional and was not enabled because no provider credential or provider SDK was supplied. A real judge must be clearly labeled with provider, model, and raw usage metadata.

## Metrics
- Relevance: prompt-token overlap
- Completeness: response length heuristic
- Clarity: sentence structure and length heuristic
- Factual consistency: reference overlap when a reference is supplied
- Instruction adherence: basic response requirements
- Overall: arithmetic mean of the five metrics
