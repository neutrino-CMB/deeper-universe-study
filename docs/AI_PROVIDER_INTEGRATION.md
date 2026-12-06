# NEXUS AI Provider Integration Notes

This document records verified provider integration facts and the adapter design. It does not contain API keys, account identifiers, or private proxy credentials.

## Design rules

- Keep provider configuration separate from chat/business logic.
- Store a provider's display name, API protocol, base URL, model ID, region/workspace requirement, and capability flags independently.
- Implement a provider adapter even when the wire format is OpenAI-compatible. Compatibility is not a guarantee that every parameter, streaming event, tool call, or modality behaves identically.
- Never commit API keys or embed a shared project key in the APK. A key entered by an individual user is still extractable from a compromised client; the safer shared-service design is a backend relay with per-user authentication, quotas, and secret storage.
- Make proxy/relay routing optional and configurable. Do not silently route a user's prompts through an unknown third party. Show the destination/provider and explain that prompt content is sent to that provider.
- Do not make one provider's failure block local study features.

## GLM / Zhipu

The official Zhipu documentation confirms an OpenAI-compatible API and gives this mainland endpoint:

- Base URL: `https://open.bigmodel.cn/api/paas/v4/`
- Authentication: Bearer API key
- Chat path: `/chat/completions`
- Example model in the current official guide: `glm-5.4`

Official documentation: https://docs.bigmodel.cn/cn/guide/develop/openai/introduction

The official guide shows that a basic OpenAI SDK migration changes the API key and base URL. It also warns that some scenarios differ from OpenAI. Thinking fields, tool calls, image input, streaming chunks, and model-specific capabilities therefore need adapter-level handling and tests.

**Connectivity note:** API compatibility does not prove that a given device/network/region can reach the host. NEXUS should first attempt the configured official endpoint and report DNS, TLS, timeout, HTTP status, and provider error separately. A user-configured relay may be offered as an alternative route when their network cannot reach the endpoint. Do not hardcode the user's previous Cloudflare Worker URL or credentials.

## Xing / 星辰: provider identity must be confirmed

The label “星辰大模型” is used by more than one service. Do not assume these endpoints or keys are interchangeable.

### Alibaba Cloud Model Studio Xing

Official documentation describes `Xing/Xing4.1-Preview` as a model served through Alibaba Cloud Model Studio. The documented service is available in the Beijing region and requires the corresponding Model Studio workspace ID and API key.

- Base URL pattern: `https://{WorkspaceId}.cn-beijing.maas.aliyuncs.com/compatible-mode/v1`
- Chat path: `/chat/completions`
- Model ID: `Xing/Xing4.1-Preview`
- Authentication: Bearer API key
- Text input only for this model; it supports streaming and function calling, but not built-in web search or multimodal input.
- `enable_thinking` is a provider-specific parameter, not a standard OpenAI field.

Official documentation: https://help.aliyun.com/zh/model-studio/xing

### China Telecom TeleAI / 星辰语义大模型

The official TeleAI documentation publishes an OpenAI-compatible Chat Completions endpoint:

- Endpoint: `https://api-maas.teleai.com.cn/v1/chat/completions`
- Authentication: `Authorization: Bearer <API_KEY>` or `x-api-key` (choose one)
- The exact model ID must be one enabled for the user's API key.

Official documentation: https://www.teleai.com.cn/doc/cQo5DXMRNoHECdaPasOv/hjQ3zhABy0YZFlT3o42b

TeleAI also documents a separate Responses API endpoint. That is a different protocol and should not be treated as Chat Completions.

### Other products named 星辰

There are also iFlytek 星辰/星火-related products and China Telecom TokenHub offerings. Their credentials, endpoints, model identifiers, and protocols must be checked against the exact console that issued the user's token.

## Planned adapter contract

Each adapter should expose:
- `validateConfiguration()`: local validation only; never send the key to logs.
- `testConnection()`: minimal, user-initiated request with a clear cost warning if the provider may charge.
- `streamChat()`: normalized text events, usage, finish state, and provider errors.
- Capability metadata: text, vision, tools, structured output, reasoning fields, and streaming.
- Safe diagnostics: provider ID, endpoint host, elapsed time, HTTP status, request ID, and sanitized error code. Never log authorization headers or full prompts by default.

## Open questions before enabling Xing in the app

The user must identify which platform issued their free token. Ask for the provider/platform name or a screenshot with the key/token fully hidden. Never ask the user to paste the token itself.
