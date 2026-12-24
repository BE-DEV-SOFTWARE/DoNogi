import { describe, expect, it } from "vitest";
import { noop } from "./functions";

describe("helper functions", () => {
  describe("noop", () => {
    it("returns undefined", () => {
      expect(noop()).toBeUndefined();
    });
  });
});
