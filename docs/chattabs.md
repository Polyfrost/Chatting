# Chatting Chat Tabs

## Syntax

The file for Chat Tabs is in `{MINECRAFT DIRECTORY}/OneConfig/profiles/{PROFILE}/chattabs.json`. However, Chatting versions below 1.4.2-beta5 use `{MINECRAFT DIRECTORY}/W-OVERFLOW/Chatting/chattabs.json`. The default file will look
something like this:

```json
{
  "tabs": [
    {
      "enabled": true,
      "name": "ALL",
      "unformatted": false,
      "lowercase": false,
      "color": 14737632,
      "hovered_color": 16777120,
      "selected_color": 10526880,
      "prefix": ""
    },
    {
      "enabled": true,
      "name": "PARTY",
      "unformatted": true,
      "lowercase": false,
      "regex": [
        "(?:Party|P) > .*",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} joined the party\\.",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has left the party\\.",
        "You left the party\\.",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has been removed from the party\\.",
        "Kicked (?:\\[[^\\]]+\\] )?\\w{1,16} because they were offline\\.",
        "You are not in a party right now\\.",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} invited (?:\\[[^\\]]+\\] )?\\w{1,16} to the party! They have 60 seconds to accept\\.",
        "(?s)(?:-+\\n)?(?:\\[[^\\]]+\\] )?\\w{1,16} has invited you to join (?:their|(?:\\[[^\\]]+\\] )?\\w{1,16}'s) party!(?:\\n.*)?",
        "You have joined (?:\\[[^\\]]+\\] )?\\w{1,16}'s party!",
        "The party invite (?:to|from) (?:\\[[^\\]]+\\] )?\\w{1,16} has expired\\.?",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has disconnected, they have 5 minutes to rejoin before they are removed from the party\\.",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} was removed from your party because they disconnected\\.?",
        "The party leader, (?:\\[[^\\]]+\\] )?\\w{1,16},? has disconnected, they have 5 minutes to rejoin before the party is disbanded\\.",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has disbanded the party!",
        "The party was disbanded because all invites expired and the party was empty\\.?",
        "The party was transferred to (?:\\[[^\\]]+\\] )?\\w{1,16} by (?:\\[[^\\]]+\\] )?\\w{1,16}",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has promoted (?:\\[[^\\]]+\\] )?\\w{1,16} to Party (?:Leader|Moderator)",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} is now a Party Moderator",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has demoted (?:\\[[^\\]]+\\] )?\\w{1,16} to Party Member",
        "You can't demote yourself!",
        "Party Members \\(\\d+\\)",
        "Party (?:Leader|Moderators|Members): .*",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} (?:enabled|disabled) (?:Private Game|All Invite)",
        "The party is now muted\\. ?",
        "The party is no longer muted\\.",
        "Only Party Mods, Staff and the Leader will be able to chat\\.",
        "This party is currently muted\\.",
        "There are no offline players to remove\\.",
        "You cannot invite that player(?: since they're not online)?\\.",
        "You are not allowed to invite players\\.",
        "Party Leader, (?:\\[[^\\]]+\\] )?\\w{1,16}, summoned you to their server\\.",
        "You summoned your party of \\d+ to your server\\.",
        "You summoned (?:\\[[^\\]]+\\] )?\\w{1,16} to your server\\.",
        "The party leader, (?:\\[[^\\]]+\\] )?\\w{1,16},? warped you to (?:their house|(?:\\[[^\\]]+\\] )?\\w{1,16}'s house)\\.",
        "SkyBlock Party Warp \\(\\d+ players?\\)",
        ". (?:\\[[^\\]]+\\] )?\\w{1,16} warped to your server",
        "Your party can't queue for .+ because .+ isn't online!",
        "Your party was split for balancing purposes\\.",
        "You cannot be in a party to play .+!",
        "You are now in the PARTY channel",
        "You are not in a party and were moved to the ALL channel\\."
      ],
      "color": 14737632,
      "hovered_color": 16777120,
      "selected_color": 10526880,
      "prefix": "/pc "
    },
    {
      "enabled": true,
      "name": "GUILD",
      "unformatted": true,
      "lowercase": false,
      "regex": [
        "(?:Guild|G|Officer|O) > .*",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} joined the guild!",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} left the guild[.!]",
        "You left the guild\\.",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} was kicked from the guild by (?:\\[[^\\]]+\\] )?\\w{1,16}!",
        "(?:\\[[^\\]]+\\] )?\\w{1,16} has requested to join the Guild!",
        "Click here to accept or type /guild accept \\w{1,16}!",
        "(?s)(?:-+\\n)?(?:\\[[^\\]]+\\] )?\\w{1,16} has invited you to join their guild, .+!(?:\\n.*)?",
        "The guild invite from .+ has expired\\."
      ],
      "color": 14737632,
      "hovered_color": 16777120,
      "selected_color": 10526880,
      "prefix": "/gc "
    },
    {
      "enabled": true,
      "name": "PM",
      "unformatted": true,
      "lowercase": false,
      "regex": [
        "(?:To|From) (?:\\[[^\\]]+\\] )?\\w{1,16}: .*",
        "PM [<>] (?:\\[[^\\]]+\\] )?\\w{1,16}: .*"
      ],
      "color": 14737632,
      "hovered_color": 16777120,
      "selected_color": 10526880,
      "prefix": "/r "
    }
  ],
  "version": 7
}
```

The `version` property stores the version number of the Chat Tabs JSON file. This should not be touched unless you have
an older Chat Tab JSON and would like Chatting to automatically migrate to the newer version. The current version is `7`
.

The `tabs` property stores all the chat tabs, in the order they should be displayed in. By default, there are 4 chat
tabs - ALL, PARTY, GUILD, and PM. ALL simply shows all messages; nothing is filtered. PARTY shows only party messages,
GUILD shows only guild messages, and PM only shows private messages. These can be modified to the user's free will.

### Tab Syntax

This is the PARTY chat tab from Chat Tabs JSON version 6. We will be using this as an example, as it utilizes most of the
chat tab features that you may want to use.

```json
{
  "enabled": true,
  "name": "PARTY",
  "unformatted": false,
  "starts": [
    "§r§9Party §8> ",
    "§r§9P §8> ",
    "§eThe party was transferred to §r",
    "§eKicked §r"
  ],
  "contains": [
    "§r§ehas invited you to join their party!"
  ],
  "ends": [
    "§r§eto the party! They have §r§c60 §r§eseconds to accept.§r",
    ...
    "§r§e because they were offline.§r"
  ],
  "equals": [
    "§cThe party was disbanded because all invites expired and the party was empty§r"
  ],
  "regex": [
    "(§r)*(§9Party §8>)+(.*)",
    "(?:(?:§[a-zA-Z0-9])*\\[(...seconds to accept\\.§r",
    "(?:(?:§[a-zA-Z0-9])*\\[(?:(?:VIP)... §r§ehas left the party\\.§r",
    "(?:(?:§[a-zA-Z0-9])*\\[(?:(?:VIP...joined the party\\.§r",
    ...
    "(§r)*(§9P §8>)+(.*)"
  ],
  "color": 14737632,
  "hovered_color": 16777120,
  "selected_color": 10526880,
  "prefix": "/pc "
}
```

The `enabled` property allows you to disable a chat tab without removing the tab from the JSON file. Users will be able
to directly manage this property via a GUI in the future.

The `name` property allows you to customize the display name of the tab.

The `unformatted` property allows you to toggle whether the filters go through the raw message sent or the message
without color / formatting codes. For example...

BEFORE

```json
{
  "enabled": true,
  "name": "EXAMPLE",
  "unformatted": false,
  "starts": [
    "§r§9Message §8> "
  ]
}
```

AFTER

```json
{
  "enabled": true,
  "name": "EXAMPLE",
  "unformatted": true,
  "starts": [
    "Message > "
  ]
}
```

The `starts` property allows you to only allow a message if it starts with a string in the `starts` property. For
example, if a message which contents were "Hello!", it would not be allowed, as it does not start anything in
the `starts` property.

The `contains` property allows you to only allow a message if it contains a string in the `contains` property.

The `ends` property does a similar function, except only allowing a message if it **ends** with anything in the `ends`
property rather than if it starts with anything.

The `equals` property allows you to only allow a message if it equals with a string in the `equals` property. **_THIS IS
CASE SENSITIVE._**

The `regex` property allows you to only allow a message if it matches a regex in the `regex` property.

You can append `ignore_` to `starts`, `ends`, `equals`, or `regex` to ignore messages that match rather than allow, and
of course use both at the same time.

The `color` property allows you to change the color of the chat tab text. It is in RGBA format.

The `hovered_color` property allows you to change the color of the chat tab text while being hovered. This takes
priority over the `color` property. Like the `color` property, it is in RGBA format.

The `selected_color` property allows you to change the color of the chat tab text while selected. This takes priority
over all the other color properties. Like the other color properties, it is in RGBA format.

The `prefix` property appends the prefix to any message sent while in the specific chat tab **if it is not a command**.
This can be used to automatically send messages in a specific channel in servers, like in Hypixel. This is no longer required as of version 5.

The `lowercase` property makes the message trigger lowercase.

## Chat Tabs JSON Changelogs

### Version 7
- PARTY, GUILD, and PM now match the message without color / formatting codes, using regexes that must match the whole
  message. Player chat always starts with the sender's name, so it can no longer be mistaken for a party, guild, or
  private message event, and mods that recolor or shorten these messages no longer break the tabs.
- GUILD now also shows officer chat and guild events such as joins, leaves, kicks, join requests, and invites.
- Existing PARTY, GUILD, and PM tabs are only updated if their filters still match a previous default. Customized tabs
  are left as they are.

### Version 6 (Chatting 1.4.2 beta5)
- Changed PM tab to use regex instead of starts and sets `unformatted` to false
- Changed directory of Chat Tabs JSON to `{MINECRAFT DIRECTORY}/OneConfig/profiles/{PROFILE}/chattabs.json`

### Version 5 (Chatting 1.4.0 [04363f5])
- The `prefix` property is no longer a required property.
- Added `lowercase` property

### Version 4 (Chatting 1.4.0 [eece3cb])
- Added color text options (`color`, `hovered_color`, and `selected_color`)
- `version` is now actually an integer

### Version 3 (Chatting 1.4.0-alpha1)
- Added `ignore_` options (`ignore_starts`, `ignore_ends`, `ignore_equals`, and `ignore_regex`)

### Version 2 (1.0.0)
- Added `enabled` property