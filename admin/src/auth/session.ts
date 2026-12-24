export type User = {
  id: string;
  email: string;
  username: string;
  role: "admin" | "moderator" | "user";
};

export type Session = {
  accessToken: string;
  refreshToken: string;
  user: User;
};

const KEY = "donogi.session";
const listeners = new Set<() => void>();

const read = (): Session | null => {
  try {
    return JSON.parse(localStorage.getItem(KEY) ?? "null");
  } catch {
    return null;
  }
};

let current = read();

export const getSession = () => current;

export const setSession = (session: Session | null) => {
  current = session;
  if (session) {
    localStorage.setItem(KEY, JSON.stringify(session));
  } else {
    localStorage.removeItem(KEY);
  }
  listeners.forEach((listener) => listener());
};

export const subscribe = (listener: () => void) => {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
};

// Keep the other tabs in sync
window.addEventListener("storage", (event) => {
  if (event.key === KEY) {
    current = read();
    listeners.forEach((listener) => listener());
  }
});
