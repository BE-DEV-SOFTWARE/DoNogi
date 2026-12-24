import { AdType } from "@/helpers/enums";
import { render, screen } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { AdInfoSection } from "./AdInfoSection";

const mockProps = [
  {
    id: "testid1",
    userPosted: { id: "1", username: "testuser1", email: "test@test1.com" },
    validatedBy: "testval1",
    adType: AdType.FoundAPet,
  },
  {
    id: "testid2",
    userPosted: { id: "2", username: "testuser2", email: "test@test2.com" },
    validatedBy: "testval2",
    adType: AdType.LostMyPet,
  },
];

describe("AdInfoSection component", () => {
  it("diplays correct data", () => {
    render(
      <>
        <AdInfoSection {...mockProps[0]} />
        <AdInfoSection {...mockProps[1]} />
      </>,
    );

    mockProps.forEach((item) => {
      expect(screen.getByText(item.userPosted.email)).toBeInTheDocument();
      expect(screen.getByText(item.validatedBy)).toBeInTheDocument();
      expect(screen.getByText(item.id)).toBeInTheDocument();
    });

    expect(screen.getByText("pet")).toBeInTheDocument();
    expect(screen.getByText("owner")).toBeInTheDocument();
  });

  it("matches snapshot", () => {
    const result = render(
      <>
        <AdInfoSection {...mockProps[0]} />
        <AdInfoSection {...mockProps[1]} />
      </>,
    );

    expect(result).toMatchSnapshot();
  });
});
