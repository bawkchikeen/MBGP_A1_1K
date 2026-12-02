# Week 5 — ViewModel starter

**Hand out at the start of the Week 5 lab.** The wiring is done for you.
The logic is yours to write.

This is the Week 2 scaffold with five new files. Tab 3 shows **"Loading…"**
forever until you finish the TODOs. That is expected.

## The files

| File | Layer | State |
|---|---|---|
| `data/User.kt` | Data | ✅ Complete |
| `data/UserApi.kt` | Data | ✏️ TODO 1–4: the request and the parsing |
| `ui/user/UiState.kt` | UI state | ✅ Complete |
| `ui/user/UserViewModel.kt` | UI state | ✏️ TODO 5–9: start the fetch, set each state |
| `ui/user/UserScreen.kt` | UI | ✏️ TODO 10–12: skeleton, content, error with Retry |

`MainActivity.kt` already shows `UserScreen()` on tab 3.

## TODO objectives

1. **TODO 1–4, the data layer.** The request and the parsing. Tab 3 still
   shows "Loading…": nothing calls `fetchUser()` until the ViewModel does.
2. **TODO 5–9, the ViewModel.** Run it: tab 3 shows the user's name. Turn on
   airplane mode and restart the app: it shows your failure message.
3. **TODO 10–12, the screen.** A real skeleton, all three fields, and a
   Retry button.

## Where to look

Each TODO has a code snippet in the Week 5 slides (Coroutines & Networking),
unless another week is named.

| TODO | File | Slide |
|---|---|---|
| 1–3 | `UserApi.kt` | The request |
| 4 | `UserApi.kt` | Parsing the response |
| 5 | `UserViewModel.kt` | Exposing it to Compose |
| 6 | `UserViewModel.kt` | `viewModelScope` |
| 7–9 | `UserViewModel.kt` | Putting it together |
| 9 (the message) | `UserViewModel.kt` | ⚠️ Never show the raw exception |
| 10 | `UserScreen.kt` | The skeleton |
| 11 | `UserScreen.kt` | Why `sealed` (the `Ready` branch); Material 3 gives you the look (Week 3) for text styles |
| 12 | `UserScreen.kt` | ⚠️ Never show the raw exception; Hook up the button (Week 4) for `onRetry` |

## You are done when

- [ ] Tab 3 shows a skeleton, then the user's name, email and city
- [ ] With airplane mode on, it shows a message a user can act on, and **Retry**
- [ ] Turning airplane mode off and pressing **Retry** loads the user
- [ ] Rotating the device does not start a new request
- [ ] Each TODO is its own commit

## Then make it yours

This fetches **one user**. Your Assignment 1 app needs **your own data**:
change `User`, `ENDPOINT` and `parse()` to match the API you chose,
or one you made on [mockapi.dog](https://mockapi.dog/en).
