import { render, screen } from "@testing-library/react";
import PlayerArea from "./PlayerArea";

test("the right panel identifies your turn and updates when another player becomes active", () => {
  const me = { id: 1, username: "player1", playerState: "CLIMBING" };
  const other = { id: 2, username: "player2", playerState: "WAITING" };
  const players = [me, other];
  const { rerender } = render(<PlayerArea match={{ currentTurnPlayer: me }} players={players} visible currentUserUsername="player1" />);

  expect(screen.getByText("Your turn", { exact: true })).toBeVisible();
  expect(screen.getByText("Climbing", { exact: true })).toHaveClass("player-state--climbing");
  expect(screen.getByRole("heading", { name: "player1" }).closest("article")).toHaveClass("player-card--on-turn");
  expect(screen.getByRole("heading", { name: "player2" }).closest("article")).not.toHaveClass("player-card--on-turn");

  rerender(<PlayerArea match={{ currentTurnPlayer: other }} players={players} visible currentUserUsername="player1" />);
  expect(screen.getByText("On turn", { exact: true })).toBeVisible();
  expect(screen.getByRole("heading", { name: "player1" }).closest("article")).toHaveClass("player-card--self");
  expect(screen.getByRole("heading", { name: "player1" }).closest("article")).not.toHaveClass("player-card--on-turn");
  expect(screen.getByRole("heading", { name: "player2" }).closest("article")).not.toHaveClass("player-card--self");
  expect(screen.getByRole("heading", { name: "player2" }).closest("article")).toHaveClass("player-card--on-turn");

  const preparing = { ...other, playerState: "PREPARING" };
  rerender(<PlayerArea match={{ currentTurnPlayer: preparing }} players={[me, preparing]} visible currentUserUsername="player1" />);
  expect(screen.getByText("Preparing", { exact: true })).toHaveClass("player-state--preparing");

  rerender(<PlayerArea match={{ currentTurnPlayer: me }} players={players} visible={false} currentUserUsername="player1" />);
  expect(screen.getByRole("button", { name: "Tu turno · Mostrar" })).toBeVisible();
});
