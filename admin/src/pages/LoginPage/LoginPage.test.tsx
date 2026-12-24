import * as requests from "@/api/requests";
import { getSession, setSession } from "@/auth/session";
import { render, screen, userEvent } from "@/test/utils";
import { beforeEach, expect, it, vi } from "vitest";
import { LoginPage } from "./LoginPage";

vi.mock("@/api/requests");

const logIn = async (role: "admin" | "user") => {
  vi.mocked(requests.requestCode).mockResolvedValue({} as never);
  vi.mocked(requests.verifyCode).mockResolvedValue({
    accessToken: "access",
    refreshToken: "refresh",
    user: { id: "1", email: "ania@example.com", username: "Ania", role },
  });
  render(<LoginPage />);
  await userEvent.type(screen.getByLabelText("Email"), "ania@example.com");
  await userEvent.click(screen.getByText("Send me a code"));
  await userEvent.type(
    await screen.findByLabelText("Code sent to ania@example.com"),
    "123456",
  );
  await userEvent.click(screen.getByText("Log in"));
};

beforeEach(() => setSession(null));

it("logs in with the code sent by email", async () => {
  await logIn("admin");
  expect(requests.verifyCode).toHaveBeenCalledWith(
    "ania@example.com",
    "123456",
  );
  await vi.waitFor(() => expect(getSession()?.user.role).toBe("admin"));
});

it("refuses accounts that are not moderators", async () => {
  await logIn("user");
  expect(
    await screen.findByText("This account is not a moderator"),
  ).toBeInTheDocument();
  expect(getSession()).toBeNull();
});
