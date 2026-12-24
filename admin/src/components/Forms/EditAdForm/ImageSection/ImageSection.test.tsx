import { render } from "@/test/utils";
import { describe, expect, it } from "vitest";
import { ImageSection } from "./ImageSection";

describe("ImageSection component", () => {
  it("matches snapshot", () => {
    const result = render(<ImageSection pictures={["", ""]} />);

    expect(result).toMatchSnapshot();
  });
});
