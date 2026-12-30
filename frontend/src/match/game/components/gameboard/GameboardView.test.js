import { fireEvent, render, screen } from "@testing-library/react";
import GameboardView from "./GameboardView";

const hold = (id, x, y, color, occupied = false) => ({
  id,
  position_x: x,
  position_y: y,
  holdColor: color,
  isThereAPlayer: occupied,
});

const sectionsFor = (holds) => [{ level: 1, stageLeft: { holds }, stageRight: { holds: [] } }];

test("highlights only reachable free holds using matching ropes and full distance", () => {
  const sections = sectionsFor([
    hold(1, 3, 14, "RED"),
    hold(2, 3, 14.1, "RED"),
    hold(3, 1, 11, "BLUE"),
    hold(4, 1, 11, "RED", true),
  ]);
  const player = {
    startLineCrossed: true,
    currentHold: hold(10, 0, 10, "GREEN"),
    ropesInventory: [{ ropeColor: "RED", length: 5 }],
  };
  const move = jest.fn();
  const { rerender } = render(<GameboardView sections={sections} currentPlayer={player} onHoldClick={move} />);

  expect(screen.getByTitle(/\[RED\] \(3, 14\)/)).toHaveClass("gameboard-hold--reachable");
  expect(screen.getByTitle(/\[RED\] \(3, 14.1\)/)).not.toHaveClass("gameboard-hold--reachable");
  expect(screen.getByTitle(/\[BLUE\]/)).not.toHaveClass("gameboard-hold--reachable");
  expect(screen.getByTitle(/\[RED\] \(1, 11\)/)).not.toHaveClass("gameboard-hold--reachable");
  fireEvent.click(screen.getByTitle(/\[BLUE\]/));
  expect(move).toHaveBeenCalledWith(3);

  rerender(<GameboardView sections={sections} currentPlayer={player} />);
  expect(screen.getByTitle(/\[RED\] \(3, 14\)/)).not.toHaveClass("gameboard-hold--reachable");
});

test("first climb highlights free holds at or below 15 meters without ropes", () => {
  const sections = sectionsFor([
    hold(1, 50, 15, "BLUE"),
    hold(2, 1, 15.1, "BLUE"),
    hold(3, 1, 10, "RED", true),
  ]);
  render(<GameboardView sections={sections} currentPlayer={{ startLineCrossed: false, ropesInventory: [] }} onHoldClick={jest.fn()} />);

  expect(screen.getByTitle(/\(50, 15\)/)).toHaveClass("gameboard-hold--reachable");
  expect(screen.getByTitle(/\(1, 15.1\)/)).not.toHaveClass("gameboard-hold--reachable");
  expect(screen.getByTitle(/\(1, 10\)/)).not.toHaveClass("gameboard-hold--reachable");
});
