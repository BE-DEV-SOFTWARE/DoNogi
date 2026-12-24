import { render, screen } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { AdminInfoSection } from "./AdminInfoSection";

const mockData = [
  { externalAdLink: "testlink1" },
  { externalAdLink: "testlink2" },
];

describe("AdminInfoSection component", () => {
  it("diplays correct data", () => {
    render(
      <>
        <AdminInfoSection {...mockData[0]} />
        <AdminInfoSection {...mockData[1]} />
      </>,
    );

    mockData.forEach((item) => {
      screen.getByText(item.externalAdLink);
    });
  });

  it("diplays correct data", () => {
    render(
      <>
        <AdminInfoSection {...mockData[0]} />
        <AdminInfoSection {...mockData[1]} externalAdLink="" />
      </>,
    );

    expect(screen.getByText(mockData[0].externalAdLink)).toBeInTheDocument();
    expect(
      screen.queryByText(mockData[1].externalAdLink),
    ).not.toBeInTheDocument();
  });

  it("matches snapshot", () => {
    const result = render(
      <>
        <AdminInfoSection {...mockData[0]} />
        <AdminInfoSection {...mockData[1]} />
      </>,
    );

    expect(result).toMatchSnapshot();
  });
});
