# API Data Fetching

The API example fetches users from `https://jsonplaceholder.typicode.com/users` when `ApiDataFetching` mounts.

## States

- Loading: shown while the request is pending.
- Success: displays ID, name, email, company, and city.
- Error: shown if live API access or the network fails.
- Retry: starts a new request.
- Fallback: clearly labelled local mock data is used if live access is unavailable.

## AbortController

An `AbortController` is passed to `fetch()`. The effect cleanup aborts the pending request when the component unmounts or a retry starts. Stale responses are prevented from updating the UI after abort.
