import { REGEXP_FIND_CAPITALIZED_LETTER } from "@/helpers/consts";
import { PetColor, PetGender, PetSize, PetType } from "@/helpers/enums";
import { render, screen } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { PetInfoSection } from "./PetInfoSection";

const mockData = {
  gender: PetGender.Male,
  breed: "Testbreed",
  petType: PetType.Dog,
  colors: [PetColor.Black],
  petSize: PetSize.Medium,
  coordinates: {
    lat: 12,
    lng: 12,
  },
  date: "2023-12-18T13:21:08.096Z",
  description: "Testdescription",
  address: "Testaddress",
};

describe("PetInfoSection component", () => {
  it("matches the snapshot", () => {
    const result = render(<PetInfoSection {...mockData} />);

    expect(result).toMatchSnapshot();
  });

  it("diplays correct breed", () => {
    render(<PetInfoSection {...mockData} />);

    expect(
      screen.getByText(
        mockData.breed
          .match(REGEXP_FIND_CAPITALIZED_LETTER)!
          .slice(0, -1)
          .join(" "),
      ),
    ).toBeInTheDocument();
  });

  it("diplays correct breed when breed not specified", () => {
    render(<PetInfoSection {...mockData} breed="" />);

    expect(screen.getByText("NO DATA")).toBeInTheDocument();
  });
});
