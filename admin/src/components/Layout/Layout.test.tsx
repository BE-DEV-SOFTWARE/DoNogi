import { render, screen } from "@/test/utils";
import { describe, it } from "vitest";

describe("Layout component", () => {
  it("matches snapshot", () => {
    render(<>tets </>);

    // expect(result).toMatchSnapshot();
    screen.debug();
  });
});
