# NEXUS AI Provider Integration

Verified on 2026-12-06 against the official provider documentation. This file contains public endpoint metadata only. It must never contain API keys, tokens, personal credentials, or a private proxy URL.

## Initial providers

NEXUS will initially offer three independent providers:

1. China Telecom TeleAI / 星辰语义大模型
2. Zhipu GLM
3. DeepSeek V4.1

They may share a common chat-completions transport where compatible, but each gets its own provider adapter and capability metadata. Similar wire formats do not guarantee identical model features or parameters.

## 1. China Telecom TeleAI / 星辰

The user's provider identity is confirmed as China Telecom / 天翼 AI platform, not Alibaba Xing.

Official Chat Completions endpoint:
- URL: `https://api-maas.teleai.com.cn/v1/chat/completions`
- Authentication: `Authorization: Bearer <API_KEY>` OR `x-api-key: <API_KEY>`; use exactly one.
- Content-Type: `application/json`
- Model IDs documented by TeleAI: `Xing4.0-29B-A4B`, `TeleChat3-438B-A24B`, `Xing4.1-Preview`. The exact model must be enabled for the user's key; model IDs are case-sensitive.
- Optional `session-id` is for multi-turn sessions; do not send it for stateless one-shot requests.
- The documented API supports streaming and `stream_options.include_usage`.

Official documentation:
https://www.teleai.com.cn/doc/cQo5DXMRNoHECdaPasOv/hjQ3zhABy0YZFlT3o42b

NEXUS should let the user select or enter the model ID instead of assuming that every model is available under every key. The platform token must be treated as secret.

## 2. Zhipu GLM

Official OpenAI-compatible API base URL:
- Base URL: `https://open.bigmodel.cn/api/paas/v4`
- Chat Completions path: `/chat/completions`
- Authentication: `Authorization: Bearer <API_KEY>`
- Current official examples include `glm-5.4`; the same guide also documents `glm-5.2` reasoning and `glm-5.3-flash` image input. NEXUS uses `glm-5.4` as a starting preset, but the selected model must be available to the user's key/account.

Official documentation:
https://docs.bigmodel.cn/cn/guide/develop/openai/introduction

The official docs show an OpenAI-compatible SDK setup using the above base URL. GLM has provider-specific model capabilities and parameters. NEXUS must not assume all OpenAI parameters, multimodal inputs, reasoning fields, or tool-call formats work identically for all GLM models.

### Direct access vs relay

An official API endpoint being OpenAI-compatible does not guarantee that it is reachable from every network. NEXUS should:
1. Use the official endpoint by default.
2. Show clear diagnostics for DNS/TLS/timeout/HTTP errors.
3. Allow an optional user-configured HTTPS relay when the user's network cannot reach the endpoint.
4. Never silently route prompts through an unknown third party.

The user's previous Cloudflare relay is not hardcoded. If a relay is added, it should be explicitly configured and its operator/data handling clearly shown.

## 3. DeepSeek V4.1

Official OpenAI-compatible API:
- Base URL: `https://api.deepseek.com`
- Chat Completions path: `/chat/completions`
- Authentication: `Authorization: Bearer <API_KEY>`
- Current V4.1 Flash model ID: `deepseek-flash`
- Current API-served version documented by DeepSeek: `DeepSeek-V4.1-Flash-1017`
- DeepSeek also lists `deepseek-v4-pro` as a separate model.

Official documentation:
https://api-docs.deepseek.com/
https://api-docs.deepseek.com/updates/

Important version note: the current V4.1 Flash model is called using `deepseek-flash`, not necessarily a literal `deepseek-v4.1` model ID. Legacy `deepseek-v4-flash` and `deepseek-v4-flash-vision-exp` names are documented as retired aliases routed to V4.1 Flash. Do not use an assumed model ID; make it configurable.

DeepSeek documents thinking controls such as `thinking` and `reasoning_effort`. Keep these provider-specific fields inside the DeepSeek adapter instead of adding them indiscriminately to all providers.


## Direct endpoint policy

GLM's documented OpenAI-compatible base URL is `https://open.bigmodel.cn/api/paas/v4`, with Bearer authentication. There is no API requirement to use a Cloudflare relay. Direct reachability is a network-path question: DNS, TLS, ISP routing, regional policy, or a local proxy can affect it. NEXUS therefore tries the official endpoint first and only uses a custom HTTPS relay if the user explicitly configures one.

For TeleAI Chat Completions, the official endpoint is `https://api-maas.teleai.com.cn/v1/chat/completions`. The platform accepts either `Authorization: Bearer <API_KEY>` or `x-api-key: <API_KEY>`, but not both. NEXUS currently uses the documented Bearer option. If the account-specific token or network rejects that path, show the HTTP/network diagnostic rather than silently changing authentication or routing.

For DeepSeek V4.1 Flash, use `https://api.deepseek.com` and model ID `deepseek-flash`. DeepSeek's current API documentation identifies this as the V4.1 Flash model; do not assume a literal `deepseek-v4.1` ID.

## Provider adapter contract

Each provider adapter should expose:
- Configuration validation without making a network call.
- A user-triggered connection test.
- A normalized chat request/response path, including streaming.
- Capabilities: text, vision, tools, structured output, reasoning controls, and streaming.
- Sanitized diagnostics: provider ID, endpoint host, elapsed time, HTTP status, request ID, and safe error code.

Do not log authorization headers, API keys, or full prompts by default.

## Credential handling and privacy

- Never commit user API keys or tokens to GitHub.
- Never place shared project API keys in source code or APK assets.
- User-provided personal keys should be stored only on-device using Android Keystore-backed encryption, with a clear delete action.
- Any shared backend relay must use server-side secret storage, per-user authentication, rate limits, quotas, and clear disclosure of where prompts are sent.
- Before a request leaves the device, show which provider receives the prompt. Local learning records should not be sent unless relevant and explicitly enabled.

## Implementation order

1. Add the provider catalog and settings model without credentials.
2. Add secure local credential storage.
3. Implement and test each provider adapter separately.
4. Add an explicit connection-test screen and sanitized diagnostics.
5. Add opt-in context sharing from learning records.
