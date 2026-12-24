import { render, screen } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { PetProfileSection } from "./PetProfileSection";

describe("PetProfileSection component", () => {
  // it("matches snapshot", () => {
  //   const result = render(<PetProfileSection />);

  //   expect(result).toMatchSnapshot();
  // });

  it("has fields", () => {
    render(<PetProfileSection />);
    const petType = screen.getByText("Choose pet's type");
    const petGender = screen.getByText("Choose pet's gender");
    const petColors = screen.getByText("Choose pet’s colors");
    const petSize = screen.getByText("Choose pet's size");
    const petBreed = screen.getByText("Choose pet's breed");

    expect(petType).toBeInTheDocument();
    expect(petGender).toBeInTheDocument();
    expect(petColors).toBeInTheDocument();
    expect(petSize).toBeInTheDocument();
    expect(petBreed).toBeInTheDocument();
  });

  //   it("has pet type values", () => {
  //     render(<PetProfileSection />);
  //     const petType = screen.getByText("Choose pet's type")
  //     fireEvent.click(petType, {target: {value: "Cat"}})
  //     const options = screen.getAllByPlaceholderText("Choose pet's type")
  //     console.log(options)
  // })
});
