ARG BASE_IMAGE=poetassistant-agent-base:latest
FROM ${BASE_IMAGE} AS base

# Run the official Mistral CLI installation script.
FROM base AS installmistral

# Install Android skill for mistral-vibe
RUN android skills add --all --agent=mistral-vibe && \
    mkdir -p "${HOME}/.agents/skills"

RUN curl -LsSf https://mistral.ai/vibe/install.sh | bash

RUN mv "${HOME}/.vibe/skills" "${HOME}/.agents/."

# Verify installations.
RUN vibe --version

CMD ["vibe"]
