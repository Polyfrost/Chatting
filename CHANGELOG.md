# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- HUDs can be moved in front of or behind the chat window from the HUD editor, with a OneConfig version that supports ordering HUDs. On Minecraft 1.21.1 and newer, chat still covers them while the chat screen is open

### Changed

- Updated to OneConfig 1.13.0
- Reduced the freeze when taking a chat screenshot
- Improved the performance of chat tabs and chat search on servers with many players
- Button Shadow, Extend Chat Background, the button icon colors and the Screenshotting options are now grayed out while other options make them do nothing

### Fixed

- Fixed HUDs with Show in Chat off still showing while peeking chat
- Fixed chat disappearing while typing or peeking when Show in F3 or Show in Tab is off
- Fixed chat tabs being lost when their file can't be read, the old file is now kept as a backup
- Fixed a failed chat screenshot crashing the game on 1.21.1 and newer
- Fixed chat shortcuts being lost when their file can't be read, the old file is now kept as a backup
- Fixed the chat window's HUD settings resetting on every launch while the vanilla chat scale is set to 0%
- Fixed chat tabs adding their prefix to empty messages and commands with a leading space on 1.21.1+

## [3.2.11] - 2026-12-25

### Changed

- Updated to OneConfig 1.12.1
- Required Fabric Loader 0.19.5
- Improved how the own message highlight detects your messages
- Improved the performance of chat heads and chat tabs

### Removed

- Removed deleting a single line with Ctrl, the delete button now always deletes the whole message

### Fixed

- Fixed deleting a message jumping chat back to the bottom
- Fixed deleting a message in a chat tab doing nothing or hiding other messages
- Fixed chat freezing on 1.8.9 with a long chat history
- Fixed chat history getting lost in tabs and search on 1.8.9
- Fixed chat heads disappearing after the player leaves
- Fixed the HUD editor chat preview bouncing on new messages on 1.8.9

## [3.2.10] - 2026-12-24

### Added

- Added an own message highlight, with options for the background color, text color and bold text
- Added input box settings for the background color, opacity and rounded corners
- Added a Hover Highlight option to turn off the hover background and the copy and delete buttons on messages
- Added officer chat and guild events to the GUILD chat tab

### Changed

- Made setting names and descriptions easier to understand
- Updated the example messages in the chat preview

### Fixed

- Fixed the PARTY and PM chat tabs missing messages that other mods recolor or shorten
- Fixed chat still showing when the Chat Window HUD is hidden with its keybind
- Fixed the Chat Window HUD not being listed under Chatting's settings
- Fixed chat hover being misaligned with chat heads on 1.8.9

## [3.2.9] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [3.2.8] - 2026-12-02

### Changed

- Chat window preview no longer shows behind the OneConfig menu, only in Edit HUD
- Required OneConfig 1.10.2

## [3.2.7] - 2026-11-17

### Fixed

- Fixed broken mixins

## [3.2.6] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0
- Chat heads are now detected faster when the chat refreshes
- Better compatibility with other mods that change the chat

### Fixed

- Fixed command shortcuts not ignoring case

## [3.2.5] - 2026-10-24

### Added

- Added a separate background color for unfocused chat

### Changed

- Improved chat performance slightly
- Required OneConfig 1.5.0

### Fixed

- Fixed copy and delete acting on the wrong message in search results and filtered chat tabs
- Fixed chat button colors
- Fixed chat buttons drawing over hover tooltips on 1.8.9
- Fixed clipboard copying on Windows and Linux
- Fixed the text shadow getting cut off in chat screenshots

## [3.2.3] - 2026-10-11

### Added

- Added support for global mod toggles

### Changed

- Required OneConfig 1.4.0

### Fixed

- Chat window now scales correctly at its default position

## [3.2.2] - 2026-10-02

### Fixed

- Fixed the chat position on 1.8.9 not aligning with newer Minecraft versions

## [3.2.1] - 2026-10-02

### Added

- Added support for Minecraft 1.8.9

### Changed

- Hovering now highlights whole chat messages instead of single lines
- Chat heads share their drawing code and use baked head textures

### Fixed

- Chat line wrapping now accounts for the chat head offset
- Fixed constant HUD updates

## [3.2.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

## [3.1.5] - 2026-09-10

### Fixed

- Fixed chat heads showing twice on MCPVP

## [3.1.4] - 2026-08-31

### Added

- Added custom chat width and height options
- Added chat head shadow and centering options

### Fixed

- Fixed screenshots not being copied to the clipboard
- Fixed search and screenshot icons being distorted on low GUI scales
- Fixed an issue with OneConfig profiles

## [3.1.3] - 2026-08-06

### Changed

- Chat Window HUD is now locked by default to prevent accidentally moving it. You can unlock it from the HUD Design Studio if you want to move it

## [3.1.2] - 2026-08-06

### Added

- Added a Chat Background Color option

### Fixed

- Fixed rare crash with Smooth Chat Scrolling

## [3.1.1] - 2026-07-29

### Changed

- Marked Chat Patches as incompatible

### Fixed

- Fixed Chat Window widget being in the wrong position in the editor and having to be dragged in manually

## [3.1.0] - 2026-07-23

### Added

- Added Rounded Chat Corners feature

## [3.0.1] - 2026-07-22

### Fixed

- Fixed command suggestions appearing immediately when pressing `/` without chat open

## [3.0.0] - 2026-07-16

### Added

- Initial release for 1.21.1–26.2

## [2.0.6] - 2024-08-07

### Added

- Allowed chat peek and scrolling in GUIs
- Added deprecation notifications to Skytils Copy Chat and SkyHanni Chat Peek

### Changed

- Chat closing is more optimized
- Made "Underlined Links" off by default

### Fixed

- Fixed border text and chat heads when screenshotting
- Fixed right click being able to screenshot
- Fixed right click copying a single line

## [2.0.5] - 2024-07-24

### Added

- Added the ability to stop the background width from extending with buttons off
- Showed a notification if the user tries to use Essential's Chat Peek

### Changed

- Optimized performance of "Chat Heads" regexes

### Fixed

- Fixed "Input Field Draft" with OptiFine
- Fixed "Chat Heads" not being drawn when closing
- Fixed false detections with "Chat Heads"
- Fixed scissor rendering with GUI opening
- Fixed "Chat Tabs" overlapping with input box
- Fixed "Smooth Chat Scrolling" with 1 line

## [2.0.4] - 2024-06-25

### Fixed

- Fixed chat scale migration

## [2.0.3] - 2024-06-25

### Fixed

- Fixed MC chat scale not being linked with Chatting's
- Fixed Chatting being able to be disabled

## [2.0.2] - 2024-06-24

### Fixed

- Fixed migration completely killing chat opacity

## [2.0.1] - 2024-06-24

### Fixed

- Fixed migration with Patcher

## [2.0.0] - 2024-06-24

### Added

- Chat Input Draft, which keeps the text you wrote in the input field after closing and restores it when opening the chat again
- Added a keybind for switching tabs (CTRL / COMMAND on macOS + TAB)
- Different Opacity When Open
- Chat Peek
- Added the ability to add shadows to and change the color of Chatting buttons
- Added the ability to choose a custom focused chat width
- Added the option to delete the full message instead of just the line using the delete button
- Added migration for old Patcher features

### Changed

- Completely rewrote chat rendering: the chat window is now movable and customizable like a normal OneConfig HUD, including its size and rounded corners, and opening and closing chat as well as fading messages are animated
- Compact Input Box now extends the input box dynamically as you type outside the box
- Relicensed to GPL 3.0 with the Minecraft exception

### Fixed

- Fixed Chat Heads offsetting all mouse input and breaking tooltips
- Fixed hide chat on consecutive messages being broken
- Fixed chat send animations happening even when the message isn't in the tab

## [1.5.3] - 2023-12-25

### Fixed

- Fixed Skytils compat notification

## [1.5.2] - 2023-12-24

### Fixed

- Fixed issues with Mixin 0.7.11

## [1.5.1] - 2023-12-24

### Added

- Added toggles for all Chatting buttons

### Changed

- Reverted broken chat head width fixes

### Fixed

- Localized key names to the OS
- Fixed transparency issues with chat fading

## [1.5.0] - 2023-11-21

### Added

- Added OneConfig, a free and open-source configuration library: press Right Shift to access any mod that uses or supports it
- Added Chat Heads
- Added the ability to right click to copy a chat message
- Added the ability to customize the tooltip text render type
- Added a delete button for individual chat lines
- Allowed selecting multiple chat tabs at the same time
- Added Smooth Messages
- Added Smooth Scrolling
- Allowed transparency in chat backgrounds
- Allowed customization of chat input box and chat button colors
- Added a spam blocker
- Added BetterChat compatibility
- Added descriptions to Chatting's settings
- Added a mod icon

### Changed

- Copying chat messages now always shows a notification
- Used new regexes for the PM chat tab
- Changed the directory of chat tabs and shortcuts

### Removed

- Removed OneCore and Essential

### Fixed

- Fixed copy chat button not rendering when Patcher's transparent chat is enabled
- Fixed chat heads making chat lines go over the chat background
- Fixed chat heads breaking tooltip hovers
- Fixed party tab detection with party join messages
- Fixed message copying in search mode
- Fixed duplicated lines missing from chat screenshots
- Fixed messages getting shuffled in whole chat screenshots

## [1.4.1] - 2022-05-23

### Fixed

- Fixed Skytils chat tabs notifications

## [1.4.0] - 2022-05-15

### Added

- Added a clear chat button that asks for confirmation
- Added `color` and `lowercase` properties to chat tabs, and made `prefix` optional

### Changed

- Chat height now has a reasonable limit

### Removed

- Removed the `stratus` command alias

### Fixed

- Fixed button height
- Fixed the alpha of the chat background

## [1.3.1] - 2022-03-05

### Added

- Added Compact Input Box

### Changed

- Replaced W-CORE with OneCore

## [1.3.0] - 2022-02-05

### Added

- Added W-CORE

### Changed

- Made the copy button 9x9
- Screenshots use 2x font scale and an image width of the longest text line
- Made the chat shortcut GUI scrollable

### Fixed

- Fixed REDACTION name highlight with bordered chat

## [1.2.0] - 2022-01-16

### Added

- Added chat background color
- Showed a notification when Skytils chat tabs or HyChat is detected
- Added a GUI that shows up if Chatting may have been installed in place of Skytils (SkyClient)

### Changed

- Made screenshots fail with Fast Render

### Removed

- Removed the scroll bar

### Fixed

- Fixed chat copy being in the wrong position
- Fixed chat tab buttons not having bordered text

## [1.1.0] - 2022-01-03

### Changed

- Changed the name from Chattils to Chatting
- Updated images
- Updated the screenshot line tooltip

### Fixed

- Fixed notification not opening the file

## [1.0.0] - 2022-01-02

### Added

- Initial release
