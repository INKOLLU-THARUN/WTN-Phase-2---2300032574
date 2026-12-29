# React Context API

Prop drilling occurs when data passes through unrelated intermediate components. Context allows providers to share state without manually forwarding props at every level.

This project creates theme, authentication and student contexts with `createContext`, provides values in provider components and consumes them through custom `useTheme`, `useAuth` and `useStudents` hooks.
