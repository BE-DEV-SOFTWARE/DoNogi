import { render, screen, userEvent } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { AdInfoSection } from "./AdInfoSection";
import { AdType } from "@/helpers/enums";

describe("AdInfoSection component", () => {
  it("matches snapshot", () => {
    const result = render(
      <AdInfoSection adId="1234" adType={AdType.FoundAPet} />,
    );

    expect(result).toMatchSnapshot();
  });
  it("changes which radio button is checked", async () => {
    render(<AdInfoSection adId="1234" adType={AdType.FoundAPet} />);
    const ownerRadioBtn = screen.getByLabelText("Owner");
    const petRadioBtn = screen.getByLabelText("Pet");

    await userEvent.click(ownerRadioBtn);
    expect(ownerRadioBtn).toBeChecked();
    expect(petRadioBtn).not.toBeChecked();

    await userEvent.click(petRadioBtn);
    expect(petRadioBtn).toBeChecked();
    expect(ownerRadioBtn).not.toBeChecked();
  });
});
