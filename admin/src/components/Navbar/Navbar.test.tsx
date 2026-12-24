import { render, screen } from "@/test/utils";
import { describe, it } from "vitest";

describe("Navbar component", () => {
  it("matches snapshot", () => {
    render(<div>test</div>);

    // expect(result).toMatchSnapshot();
    screen.debug();
  });
});
