# How to Use GitHub Copilot to Raise a PR (OpsCart)

## Purpose

This guide explains a complete, manual PR workflow using GitHub Copilot for assistance.

Important: this process does not auto-create a PR. You remain in control of branching, commits, push, and PR creation.

---

## 1. Prerequisites

Before you start, confirm all of the following:

1. You can open the OpsCart project in VS Code.
2. You are signed in to GitHub in VS Code.
3. GitHub Copilot and GitHub Copilot Chat extensions are installed and active.
4. You have push permission to the target repository.
5. Java and Maven are available locally.

Recommended checks in terminal:

~~~text
git --version
mvn -version
~~~

---

## 2. Create a Branch for Your Change

Use a focused branch name based on the task.

~~~text
git checkout -b feature/promo-normalization
~~~

Branch naming suggestions:

1. feature/short-description
2. fix/short-description
3. chore/short-description

---

## 3. Ask Copilot to Plan the Change

Open Copilot Chat in VS Code and provide a precise prompt with scope.

Example prompt:

~~~text
In OpsCart, normalize promoCode input by trimming spaces and uppercasing.
Update PromotionService and any impacted tests.
Keep behavior backward compatible.
~~~

What to ask Copilot for first:

1. Impact analysis: which files will change.
2. Step-by-step implementation plan.
3. Test cases to add or update.

---

## 4. Apply Copilot Suggestions File by File

Use Copilot edits in small chunks.

Best practice flow:

1. Start with core logic file, for example PromotionService.
2. Apply or accept only the needed changes.
3. Review diff after each file.
4. Move to unit tests.
5. Move to integration tests.

OpsCart files commonly involved:

1. src/main/java/com/example/opscart/service/PromotionService.java
2. src/main/java/com/example/opscart/service/OrderService.java
3. src/test/java/com/example/opscart/service/OrderServiceTest.java
4. src/test/java/com/example/opscart/integration/CheckoutIntegrationTest.java

---

## 5. Use Copilot for Test Generation

Ask Copilot to generate or update test cases based on your behavior change.

Example prompt:

~~~text
Add unit and integration tests in OpsCart for promo codes with mixed case and whitespace,
including save10, Save20, and invalid values.
Use existing test style and keep H2 test profile.
~~~

Minimum coverage for this change:

1. Valid promo with lowercase or mixed case.
2. Promo with leading and trailing spaces.
3. Invalid promo fallback behavior.

---

## 6. Run Local Validation Before Commit

Always validate locally before staging and committing.

~~~text
mvn clean verify
~~~

If the build fails:

1. Paste the error into Copilot Chat.
2. Ask for root cause and minimal safe fix.
3. Re-run validation.

Suggested debug prompt:

~~~text
Explain this Maven failure in OpsCart and propose the smallest safe fix.
Do not change unrelated files.
~~~

---

## 7. Review Changes Before Commit

Use Git diff and ensure scope is clean.

~~~text
git status
git diff
~~~

Review checklist:

1. No unrelated files changed.
2. Test files updated where behavior changed.
3. No secrets or tokens in code.
4. Naming and style follow repository conventions.

---

## 8. Commit with a Clear Message

Stage and commit your changes.

~~~text
git add .
git commit -m "feat: normalize promo code input and add regression tests"
~~~

Commit message format:

1. feat: new capability
2. fix: bug fix
3. docs: documentation only
4. test: tests only
5. chore: maintenance

---

## 9. Push Branch to Remote

~~~text
git push -u origin feature/promo-normalization
~~~

After first push, future pushes can be:

~~~text
git push
~~~

---

## 10. Raise PR Manually (No Auto-Generation)

You can raise PR from either GitHub web UI or GitHub CLI.

Option A: GitHub Web UI

1. Open repository in browser.
2. Click Compare and pull request for your branch.
3. Target base branch, usually main.
4. Fill title and description using repository PR template.
5. Submit PR.

Option B: GitHub CLI

~~~text
gh pr create --fill
~~~

If you want explicit fields:

~~~text
gh pr create --title "feat: normalize promo code input" --body-file .github/pull_request_template.md
~~~

---

## 11. Use Copilot to Improve PR Description

Before submitting, ask Copilot to draft a high-quality PR summary.

Example prompt:

~~~text
Write a PR description for OpsCart covering:
summary, linked issue, impacted files, validation steps, and risk notes.
Keep it concise and reviewer-friendly.
~~~

Suggested PR description sections:

1. Summary
2. Why this change
3. Files changed
4. Validation performed
5. Risks and rollback notes

---

## 12. After PR Creation

Once PR is open, use Copilot to support review and follow-up.

Useful tasks:

1. Explain reviewer comments.
2. Suggest minimal patch for each comment.
3. Update tests for edge cases raised in review.
4. Summarize final diff before merge.

Example prompt:

~~~text
Given this reviewer comment, propose the minimal code change and matching test update.
~~~

---

## 13. Quick End-to-End Command Sequence

~~~text
git checkout -b feature/promo-normalization
# apply Copilot-assisted changes in VS Code
mvn clean verify
git status
git diff
git add .
git commit -m "feat: normalize promo code input and add regression tests"
git push -u origin feature/promo-normalization
gh pr create --fill
~~~

---

## 14. Common Mistakes to Avoid

1. Raising PR without running local verify.
2. Mixing unrelated refactors in the same PR.
3. Accepting Copilot output without reviewing diff.
4. Missing tests for changed behavior.
5. Overly broad PR title and description.

---

## 15. Done Criteria

Your Copilot-assisted PR is ready when:

1. Local build and tests pass.
2. Diff is scoped and reviewed.
3. PR template fields are filled clearly.
4. Reviewers can understand what changed and why.
5. Rollback path is clear for risky changes.
