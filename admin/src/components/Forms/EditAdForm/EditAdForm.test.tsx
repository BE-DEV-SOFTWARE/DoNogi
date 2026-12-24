// import { render } from "@/test/utils";
// import { describe, expect, it } from "vitest";
// import { EditAdForm } from "./EditAdForm";
// import { AdType, PetType, PetGender, PetSize, PetColor } from "@/helpers/enums";

// temporary imports until we make tests for this component
import { screen } from "@/test/utils";
import { describe, it } from "vitest";

describe("EditAdForm component", () => {
  it("matches snapshot", () => {
    // const mockData = {
    //   id: "0987654321",
    //   postedBy: "Tom Riddle",
    //   adType: AdType.LostMyPet,
    //   petType: PetType.Dog,
    //   gender: PetGender.Male,
    //   petSize: PetSize.Big,
    //   colors: [PetColor.Red],
    //   breed: "doggo",
    //   date: new Date("December 17, 1995 03:24:00").toLocaleString(),
    //   creationDate: new Date("December 17, 1995 03:24:00").toLocaleString(),
    //   coordinates: { lng: 1, lat: 1 },
    //   isVerified: false,
    //   isResearch: false,
    //   pictures: [""],
    //   updatedDate: new Date("December 17, 1995 03:24:00").toLocaleString(),
    //   address: "",
    //   externalAdLink: "",
    //   deletedDate: "",
    //   description:
    //     "This defines the ability for a flex item to grow if necessary. It accepts a unitless value that serves as a proportion. It dictates what amount of the available space inside the flex container the item should take up.",
    // };

    // const result = render(<EditAdForm ad={mockData} />);

    // expect(result).toMatchSnapshot();
    screen.debug();
  });
});
