import { render, screen } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { ErrorPage } from "./ErrorPage";

describe("ErrorPage component", () => {
  it("has link", async () => {
    render(<ErrorPage />);

    const redirectLink = screen.getByText("Go back to main page.");
    expect(redirectLink).toBeInTheDocument();
  });
});
