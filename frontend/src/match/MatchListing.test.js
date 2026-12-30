import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { rest } from "msw";
import { server } from "../mocks/server";
import MatchListing from "./MatchListing";

test("the match listing displays up to nine matches per page", async () => {
  const matches = Array.from({ length: 10 }, (_, index) => ({
    id: index + 1,
    code: `code-${index + 1}`,
    name: `Match ${index + 1}`,
    statusGame: "NOT_STARTED",
    isPublic: true,
    users: [{ username: "player1" }],
    creator: { username: "player1" },
  }));
  server.use(rest.get("*/api/v1/matches", (_req, res, ctx) => res(ctx.json(matches))));

  render(<MemoryRouter><MatchListing /></MemoryRouter>);
  expect(await screen.findByRole("heading", { name: "Match 9", exact: true })).toBeVisible();
  expect(screen.getAllByRole("heading", { name: /^Match \d+$/ })).toHaveLength(9);
  expect(screen.queryByRole("heading", { name: "Match 10", exact: true })).not.toBeInTheDocument();

  fireEvent.click(screen.getByText("2", { selector: ".page-link" }));
  expect(screen.getByRole("heading", { name: "Match 10", exact: true })).toBeVisible();
  expect(screen.getAllByRole("heading", { name: /^Match \d+$/ })).toHaveLength(1);
});
