# Git Commit Self-Logger (ChatGPT Agent)

Automatically track **your own Git commits** in a structured, human-readable Markdown file using ChatGPT.

Every time *you* make a commit, this agent:

* reads the commit metadata and diff
* generates a concise Markdown summary
* appends it to `commit_by_me.md`

This creates a living, personal changelog of your work — useful for reviews, retrospectives, status updates, or understanding what you shipped over time.

---

## Problem Statement

As developers, we often:

* forget what we changed a week ago
* struggle to summarize work for standups, reviews, or reports
* lose context across many small commits
* want a personal, readable changelog instead of raw git logs

Git history is accurate but not explanatory.

This agent solves that by:

* automatically summarizing only your commits
* translating diffs into meaningful descriptions
* maintaining a clean Markdown history you can skim or share

All of this happens automatically on every commit you make.

---

## What This Agent Does

On every commit you author, the agent:

1. Detects the latest commit
2. Verifies it was authored by you
3. Extracts:

   * commit message
   * branch
   * commit stats
   * diff (safely truncated)
4. Sends this data to ChatGPT via the OpenAI Responses API
5. Appends a Markdown entry to `commit_by_me.md`

Optionally, it can auto-commit the updated Markdown file.

---

## Requirements

### System Requirements

* macOS or Linux
* Bash shell
* Git

### Tools

* `curl`
* `jq` (required for JSON parsing)

Install `jq` if missing:

```bash
brew install jq        # macOS
sudo apt install jq    # Ubuntu/Debian
```

### Accounts

* OpenAI account with API access
* OpenAI API key

---

## OpenAI API Key Setup (File-Based)

This agent reads the OpenAI API key from a local file instead of environment variables.

### 1. Create the config directory

```bash
mkdir -p /Users/$USER/.config/openai
```

### 2. Create the API key file

```bash
nano /Users/$USER/.config/openai/api_key
```

Paste **only** your API key into the file:

```
sk-xxxxxxxxxxxxxxxxxxxx
```

### 3. Secure the file

```bash
chmod 600 /Users/$USER/.config/openai/api_key
```

Never commit or share this file.

---

## Installation and Configuration

### 1. Navigate to your Git repository

```bash
cd /path/to/your/repo
```

Confirm it is a Git repository:

```bash
git status
```

---

### 2. Create the Git hook

```bash
touch .git/hooks/post-commit
chmod +x .git/hooks/post-commit
```

---

### 3. Add the agent script

Open the hook file:

```bash
nano .git/hooks/post-commit
# or
code .git/hooks/post-commit
```

Paste the complete `post-commit` script (including the logic that reads the API key from `/Users/$USER/.config/openai/api_key`).

Ensure the script starts with:

```bash
#!/usr/bin/env bash
```

Save and exit.

---

### 4. Optional configuration

Inside the script, you can adjust the following values:

```bash
OUT_FILE="commit_by_me.md"
AUTO_COMMIT_LOG=false
MODEL="gpt-4.1-mini"
MAX_DIFF_CHARS=120000
```

* `OUT_FILE`: Markdown file where summaries are stored
* `AUTO_COMMIT_LOG`: Automatically commit the log file if set to `true`
* `MODEL`: OpenAI model used for summarization
* `MAX_DIFF_CHARS`: Safety limit for large diffs

---

## Testing the Agent

Create a test commit:

```bash
echo "test" >> test.txt
git add test.txt
git commit -m "test commit"
```

Then check:

```bash
cat commit_by_me.md
```

You should see a new Markdown entry describing the commit.

---

## Important Notes

### Git hooks are local

* `.git/hooks/post-commit` is not versioned
* Each repository and machine requires its own setup

If you want this behavior shared across machines or team members, use a GitHub Action instead.

---

## Security Considerations

* Commit diffs are sent to OpenAI
* Avoid committing secrets or credentials
* Consider excluding files such as:

  * `.env`
  * `*.pem`
  * private keys or tokens
* Large diffs are automatically truncated for safety

---

## Possible Enhancements

* GitHub Action version
* Secret redaction before API calls
* Per-project OpenAI profiles
* Daily or weekly summary generation
* Export summaries to tools like Notion or Jira
* Multi-author support

---

## Why This Is Useful

* Zero-effort personal changelog
* Better self-reviews and retrospectives
* Faster standups and status updates
* Clearer release notes
* Long-term memory for your own code changes

---
