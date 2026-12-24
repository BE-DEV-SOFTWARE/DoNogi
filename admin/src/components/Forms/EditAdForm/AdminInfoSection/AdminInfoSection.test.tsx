import { render, screen, userEvent } from "@/test/utils";
import { describe, expect, it, vi } from "vitest";
import { AdminInfoSection } from "./AdminInfoSection";

describe("AdminInfoSection component", () => {
  it("can input external link", async () => {
    render(<AdminInfoSection externalAdLink="" onChange={vi.fn()} />);
    const input = screen.getByPlaceholderText("External link");
    const testString = "test input string";

    await userEvent.type(input, testString);

    expect(input).toHaveDisplayValue(testString);
  });
});
