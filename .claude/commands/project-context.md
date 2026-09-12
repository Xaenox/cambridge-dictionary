# Project Context Manager

Creates and maintains `project-context.yaml` files for mobile analytics projects.

## Instructions

When this skill is invoked, follow these steps:

1. **Load the skill instructions** from `docs/agents/project-context/skill/SKILL.md`
2. **Load the template** from `docs/agents/project-context/skill/project-context-template.yaml`
3. **Detect mode** based on user request and whether `project-context.yaml` exists:
   - CREATE mode: No file exists or user requests new context
   - UPDATE mode: File exists and user wants to modify specific sections
4. **Follow the workflow** defined in the skill instructions for the detected mode
5. **Save the result** to `project-context.yaml` in the project root

## Usage

```
/project-context create  - Create new project context from scratch
/project-context update  - Update existing project context
/project-context         - Auto-detect mode based on file existence
```

## Output

Creates or updates `project-context.yaml` which is used by the mobile-analytics agent for project-specific analysis context.
