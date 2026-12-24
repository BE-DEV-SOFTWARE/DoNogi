import { REGEXP_FIND_CAPITALIZED_LETTER } from "@/helpers/consts";
import { mockAdObject } from "@/test/helpers";
import { render, screen } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { AdInfoCard } from "./AdInfoCard";

describe("AdInfoCard component", () => {
  it("matches snapshot", () => {
    const result = render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );

    expect(result).toMatchSnapshot();
  });

  it("has header visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const cardHeader = screen.getByRole("heading");

    expect(cardHeader).toBeVisible();
  });

  it("has user posted field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const userPosted = screen.getByText("MISSING");

    expect(userPosted).toBeVisible();
  });

  it("has looking for field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const lookingFor = screen.getByText("pet");

    expect(lookingFor).toBeVisible();
  });

  it("has external ad link field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const externalAdLink = screen.getByText(mockAdObject.externalAdLink);

    expect(externalAdLink).toBeVisible();
  });

  it("has pet type field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const petType = screen.getByText(mockAdObject.petType);

    expect(petType).toBeVisible();
  });

  it("has pet gender field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const petGender = screen.getByText(mockAdObject.gender);

    expect(petGender).toBeVisible();
  });

  it("has pet size field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const petSize = screen.getByText(mockAdObject.petSize);

    expect(petSize).toBeVisible();
  });

  it("has date found field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const dateFound = screen.getByText(mockAdObject.date);

    expect(dateFound).toBeVisible();
  });

  it("has location address field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const locationAddress = screen.getByText(mockAdObject.address);

    expect(locationAddress).toBeVisible();
  });

  it("has location coordinates field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );

    const coordiantesString = `${mockAdObject.coordinates.lat} - ${mockAdObject.coordinates.lng}`;

    const locationCoordinates = screen.getByText(coordiantesString);

    expect(locationCoordinates).toBeVisible();
  });

  it("has description field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );

    const description = screen.getByText(mockAdObject.description);

    expect(description).toBeVisible();
  });

  it("has color fields visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const petColors = [...mockAdObject.colors];
    petColors.forEach((color) => {
      const colorItem = screen.getByText(color);
      expect(colorItem).toBeVisible();
    });
  });

  it("has breed field visible", () => {
    render(
      <AdInfoCard {...mockAdObject}>
        <></>
      </AdInfoCard>,
    );
    const mappedPetBreedValue =
      mockAdObject.breed
        ?.match(REGEXP_FIND_CAPITALIZED_LETTER)
        ?.slice(0, -1)
        .join(" ") || "NO DATA";

    const petBreedField = screen.getByText(mappedPetBreedValue);

    expect(petBreedField).toBeVisible();
  });
});
