import { render, screen, userEvent } from "@/test/utils";
import { describe, expect, it, vi } from "vitest";
import { AdminInfoSection } from "./AdminInfoSection";

describe("AdminInfoSection component", () => {
  it("matches snapshot", () => {
    const result = render(
      <AdminInfoSection externalAdLink="" onChange={vi.fn()} />,
    );

    expect(result).toMatchSnapshot();
  });

  it("can input external link", async () => {
    render(<AdminInfoSection externalAdLink="" onChange={vi.fn()} />);
    const input = screen.getByPlaceholderText("External link");
    const testString = "test input string";

    await userEvent.type(input, testString);

    expect(input).toHaveDisplayValue(testString);
  });
});
