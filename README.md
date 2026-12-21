# Random Keyboard

An Android keyboard for English and Vietnamese. It stays open when your thumb slides in from the edge of the screen.

On some phones the "back" swipe also works on top of the keyboard, so typing near Q, A, P or L keeps closing it. Random Keyboard turns the back swipe off along its own edges. Everywhere else on the screen it works as usual, including to close the keyboard.

## What it does

- English and Vietnamese only, switched with the globe key or by swiping the space bar
- Vietnamese Telex with modern tone placement (hoà, thuý, thuỵ); tone keys work right after the vowel or at the end of the word
- English words typed in Vietnamese mode are left alone where possible ("next", "windows", "wifi")
- Suggestions, auto-correction and next-word suggestions in both languages
- Optional number row (Settings > Preferences)
- Emoji, clipboard history, themes and resizing
- No internet permission

## Install

Needs Android 8 or newer on a 64-bit ARM phone.

1. Download the APK from [Releases](https://github.com/randomseasons-dev/Random-Keyboard/releases) and open it. If Play Protect warns about an unknown app, choose "Install anyway".
2. Open Random Keyboard and follow the steps to turn it on and select it.

## Telex

| Keys | Result | Keys | Result |
|---|---|---|---|
| aa ee oo | â ê ô | s | sắc (á) |
| aw ow uw (or w) | ă ơ ư | f | huyền (à) |
| dd | đ | r | hỏi (ả) |
| z | removes the tone | x | ngã (ã) |
| repeat a mark key | undoes the mark | j | nặng (ạ) |

## Credits and license

Random Keyboard is a modified version of [HeliBoard](https://github.com/HeliBorg/HeliBoard) (commit `106386356f`, November 2026), which is based on OpenBoard and the Android Open Source Project keyboard. Thank you to everyone who worked on them. Please report problems with this app here, not to HeliBoard.

The source code is licensed under the [GNU General Public License v3.0](LICENSE). Parts from the Android Open Source Project are also under the [Apache License 2.0](LICENSE-Apache-2.0), and HeliBoard's icons are under [CC BY-SA 4.0](LICENSE-CC-BY-SA-4.0).

The Vietnamese word list was made from word counts in:

- the 2022 Vietnamese news corpus of the [Leipzig Corpora Collection](https://wortschatz.uni-leipzig.de), CC BY
- the Vietnamese part of [OpenSubtitles 2018](https://opus.nlpl.eu/OpenSubtitles-v2018.php) from OPUS, based on [opensubtitles.org](https://www.opensubtitles.org)
