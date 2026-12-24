import { render, screen, userEvent } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { DescriptionSection } from "./DescriptionSection";

describe("DescriptionSection component", () => {
  it("matches snapshot", () => {
    const result = render(<DescriptionSection />);

    expect(result).toMatchSnapshot();
  });

  it("can input text area", async () => {
    render(<DescriptionSection />);
    const textarea = screen.getByRole("textbox");
    const testInput = "Lorem ipsum";

    await userEvent.type(textarea, testInput);

    expect(textarea).toHaveDisplayValue(testInput);
  });
});
