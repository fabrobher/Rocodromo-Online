import { fireEvent, render, screen } from "@testing-library/react";
import RopeBoard from "./RopeBoard";

test("shows the named longer rope after adding carabiners to the shortest", () => {
  const addCarabiner = jest.fn();
  const takeNextRope = jest.fn();
  const ropes = [
    { id: 2, name: "Red Rope 2", length: 38, numberCarabiners: 0 },
    { id: 1, name: "Red Rope 1", length: 28, numberCarabiners: 1 },
    { id: 3, name: "Red Rope 3", length: 48, numberCarabiners: 0 },
  ];
  const { rerender } = render(<RopeBoard ropesByColor={{ red: ropes }} isPreparingTurn numberCarabiners={1} onAddCarabiner={addCarabiner} onTakeNextRope={takeNextRope} />);

  const longer = screen.getByRole("button", { name: "Take Red Rope 2, 38 m, skip 1" });
  expect(longer).toHaveClass("rope-supply-button--longer");
  expect(longer).toHaveTextContent("38 m");
  fireEvent.click(longer);
  expect(takeNextRope).toHaveBeenCalledWith("red");
  fireEvent.click(screen.getByRole("button", { name: "Add carabiner to Red Rope 1" }));
  expect(addCarabiner).toHaveBeenCalledWith("red");
  expect(screen.queryByRole("status")).not.toBeInTheDocument();

  rerender(<RopeBoard ropesByColor={{ red: ropes.map(rope => rope.id === 1 ? { ...rope, numberCarabiners: 2 } : rope) }} isPreparingTurn onTakeNextRope={takeNextRope} />);
  expect(screen.getByRole("button", { name: "Take Red Rope 3, 48 m, skip 2" })).toHaveClass("rope-supply-button--longer");
});

test("disables adding carabiners when the player has none or the rope is at its limit", () => {
  const ropes = [
    { id: 1, name: "Red Rope 1", length: 28, numberCarabiners: 0 },
    { id: 2, name: "Red Rope 2", length: 38, numberCarabiners: 0 },
  ];
  const addCarabiner = jest.fn();
  const { rerender } = render(<RopeBoard ropesByColor={{ red: ropes }} isPreparingTurn numberCarabiners={0} onAddCarabiner={addCarabiner} />);
  const button = screen.getByRole("button", { name: "Add carabiner to Red Rope 1" });
  expect(button).toBeDisabled();
  fireEvent.click(button);
  expect(addCarabiner).not.toHaveBeenCalled();

  rerender(<RopeBoard ropesByColor={{ red: ropes }} isPreparingTurn numberCarabiners={1} onAddCarabiner={addCarabiner} />);
  expect(button).toBeEnabled();

  const fullRopes = [{ ...ropes[0], numberCarabiners: 1 }, ropes[1]];
  rerender(<RopeBoard ropesByColor={{ red: fullRopes }} isPreparingTurn numberCarabiners={1} onAddCarabiner={addCarabiner} />);
  expect(button).toBeDisabled();
});
