# Fix Warnings and Errors Across All Project Layout Files

Fix all Lint warnings (hardcoded strings, content descriptions, missing autofill hints) and errors (invalid resource reference in `item_user.xml`) across all layout XML files in the app module.

## User Review Required

> [!IMPORTANT]
> This plan addresses all remaining layout XML files in `res/layout/` to clean up lint warnings and build errors (such as `@username` in `item_user.xml`).

## Open Questions

- None.

## Proposed Changes

### UI Layouts & Resources

#### [MODIFY] [strings.xml](file:///C:/Users/honey/Downloads/EasyChat_Admin_Clone/MyApplication4/app/src/main/res/values/strings.xml)
- Add missing string resources for all hardcoded text across layout files.

#### [MODIFY] [item_user.xml](file:///C:/Users/honey/Downloads/EasyChat_Admin_Clone/MyApplication4/app/src/main/res/layout/item_user.xml)
- Fix invalid resource reference `android:text="@username"` to proper string or escaped string.

#### [MODIFY] All remaining layout XML files (`activity_chat.xml`, `activity_create_group.xml`, `activity_create_password.xml`, `activity_create_profile.xml`, `activity_edit_profile.xml`, `activity_find_users.xml`, `activity_login.xml`, `activity_login_phone_number.xml`, `activity_main.xml`, `activity_select_group_members.xml`, `activity_splash.xml`, `activity_welcome.xml`, `item_conversation.xml`, `item_group_member.xml`, `item_message.xml`)
- Replace hardcoded strings with `@string/...` resource references.
- Add `android:autofillHints` where missing on EditTexts.
- Add content descriptions where missing.

## Verification Plan

### Automated Tests
- Run `gradle_build` to ensure the project builds successfully with zero errors.
- Run `analyze_file` on all layout files to verify zero warnings/errors remain.

### Manual Verification
- None required (layout warnings cleanup only).
