# Telegram Bot Server

A Spring Boot application that implements a webhook endpoint for a Telegram bot. The bot responds with "Hello world" when mentioned in a chat.

## Features

- Webhook endpoint to receive Telegram bot updates
- Automatic detection when the bot is mentioned/tagged in messages
- Sends "Hello world" response when the bot is mentioned
- RESTful API integration with Telegram Bot API
- Configurable bot token and chat ID via application properties
- **Webhook security with secret token validation**
- **Clean DTO classes using Lombok**
- **Externalized configuration for Telegram API URL**

## Prerequisites

- Java 17 or higher
- Gradle
- A Telegram Bot Token (obtain from [@BotFather](https://t.me/botfather))
- Your Chat ID (can be obtained from [@userinfobot](https://t.me/userinfobot))

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd tg-bot-server
```

### 2. Configure the Application

Edit `src/main/resources/application.properties` and add your bot credentials:

```properties
# Telegram Bot Configuration
telegram.bot.token=YOUR_BOT_TOKEN_HERE
telegram.bot.chatId=YOUR_CHAT_ID_HERE
telegram.bot.api.url=https://api.telegram.org/bot

# Webhook Security Configuration (Optional)
# Set a secret token for webhook security. Leave empty to disable validation.
telegram.bot.webhook.secret=YOUR_SECRET_TOKEN_HERE
```

**Configuration Options:**
- `telegram.bot.token`: Your bot token from BotFather (required)
- `telegram.bot.chatId`: Your chat ID (required for testing)
- `telegram.bot.api.url`: Telegram Bot API base URL (default: https://api.telegram.org/bot)
- `telegram.bot.webhook.secret`: Secret token for webhook security (optional, recommended for production)

**How to get your Bot Token:**
1. Open Telegram and search for [@BotFather](https://t.me/botfather)
2. Send `/newbot` command
3. Follow the instructions to create your bot
4. Copy the token provided by BotFather

**How to get your Chat ID:**
1. Open Telegram and search for [@userinfobot](https://t.me/userinfobot)
2. Start a conversation with the bot
3. It will send you your user ID (this is your chat ID)

### 3. Build the Application

```bash
./gradlew build
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will start on port 8080 by default.

## Setting Up the Webhook

Once your application is running and accessible from the internet, you need to set up the webhook with Telegram:

### Using ngrok for Local Development

If you're running locally, you can use [ngrok](https://ngrok.com/) to expose your local server:

```bash
ngrok http 8080
```

This will give you a public URL like `https://abc123.ngrok.io`

### Register the Webhook

#### Without Secret Token

Use the following URL to register your webhook with Telegram:

```
https://api.telegram.org/bot<YOUR_BOT_TOKEN>/setWebhook?url=<YOUR_PUBLIC_URL>/webhook
```

Example:
```
https://api.telegram.org/bot123456:ABC-DEF1234ghIkl-zyx57W2v1u123ew11/setWebhook?url=https://abc123.ngrok.io/webhook
```

#### With Secret Token (Recommended)

For enhanced security, register your webhook with a secret token:

```
https://api.telegram.org/bot<YOUR_BOT_TOKEN>/setWebhook?url=<YOUR_PUBLIC_URL>/webhook&secret_token=<YOUR_SECRET_TOKEN>
```

Example:
```
https://api.telegram.org/bot123456:ABC-DEF1234ghIkl-zyx57W2v1u123ew11/setWebhook?url=https://abc123.ngrok.io/webhook&secret_token=my_super_secret_token_123
```

**Important:** Make sure the `secret_token` parameter matches the value you set in `telegram.bot.webhook.secret` in your `application.properties`.

You should receive a response like:
```json
{
  "ok": true,
  "result": true,
  "description": "Webhook was set"
}
```

### Verify Webhook Status

To check if your webhook is set correctly:

```
https://api.telegram.org/bot<YOUR_BOT_TOKEN>/getWebhookInfo
```

## Usage

1. Add your bot to a Telegram group or chat
2. Mention the bot in a message (e.g., `@your_bot_name hello`)
3. The bot will respond with "Hello world"

## API Endpoints

### POST /webhook

Receives webhook updates from Telegram.

**Request Headers:**
- `X-Telegram-Bot-Api-Secret-Token`: (Optional) Secret token for webhook authentication. Required if `telegram.bot.webhook.secret` is configured.

**Request Body:**
```json
{
  "update_id": 123456789,
  "message": {
    "message_id": 1,
    "from": {
      "id": 123456,
      "is_bot": false,
      "first_name": "John",
      "username": "john_doe"
    },
    "chat": {
      "id": 123456,
      "type": "private"
    },
    "date": 1234567890,
    "text": "@bot_name hello",
    "entities": [
      {
        "type": "mention",
        "offset": 0,
        "length": 9
      }
    ]
  }
}
```

**Response:**
```
200 OK
```

## Security

The application implements webhook security using the `X-Telegram-Bot-Api-Secret-Token` header:

- **WebhookSecurityFilter**: Validates incoming webhook requests against the configured secret token
- If no secret is configured, all requests are accepted (useful for development)
- If a secret is configured, requests without the correct token are rejected with 401/403 status codes
- Only applies to the `/webhook` endpoint

**Security Best Practices:**
1. Always use a secret token in production environments
2. Use HTTPS for your webhook endpoint
3. Keep your secret token confidential
4. Rotate your secret token periodically
