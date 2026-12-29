# Prompt Engineering

Reusable prompts are stored in `ai-service/src/main/resources/prompts/`. Controllers do not contain prompt text.

## Student summary

The prompt receives name, department, marks, and skills. It asks for strengths, one development area, and an actionable next step.

## Course recommendation

The prompt receives a student record and Eureka-discovered course names. The system instruction forbids inventing available courses.

## Learning roadmap

The prompt receives a learning goal, current level, and duration, and requires weekly milestones, outcomes, and a final project.

## Performance feedback

The prompt receives marks, attendance, and subject notes and requires constructive, measurable feedback.

## Course description

The prompt receives course metadata and requires a description, objectives, prerequisites, topics, and outcomes.
