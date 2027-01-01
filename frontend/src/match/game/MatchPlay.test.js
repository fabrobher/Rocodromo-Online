import React from "react";
import { act, fireEvent, render, screen, waitFor } from "@testing-library/react";
import MatchPlay from "./MatchPlay";
import useAutoFetchState from "../../util/useAutoFetchState";

const mockNavigate = jest.fn();
jest.mock("react-router-dom", () => ({
  ...jest.requireActual("react-router-dom"),
  useNavigate: () => mockNavigate,
}));
jest.mock("jwt-decode", () => ({
  __esModule: true,
  default: () => ({ sub: "alice" }),
}));
jest.mock("../../services/token.service", () => ({
  __esModule: true,
  default: { getLocalAccessToken: () => "test-token" },
}));
jest.mock("../../util/getIdFromUrl", () => ({
  __esModule: true,
  default: () => "MATCH01",
}));
jest.mock("../../util/useAutoFetchState", () => jest.fn());

const currentHold = { id: 1, position_x: 0, position_y: 10, holdColor: "RED", isThereAPlayer: true, occupiedByUsername: "alice" };
const targetHold = { id: 2, position_x: 0, position_y: 20, holdColor: "RED", isThereAPlayer: false };
const rope = { id: 1, ropeColor: "RED", length: 15, name: "Red Rope 1", numberCarabiners: 0 };

function createMatch({
  currentTurnPlayer = { username: "alice", playerState: "CLIMBING", climbsThisTurn: 1 },
  aliceState = "CLIMBING",
  aliceHold = currentHold,
  inventory = [rope],
} = {}) {
  const alice = {
    id: 1,
    username: "alice",
    playerState: aliceState,
    startLineCrossed: true,
    currentHold: aliceHold,
    ropesInventory: inventory,
    numberCarabiners: 1,
  };
  return {
    statusGame: "IN_PROGRESS",
    currentTurnPlayer,
    players: [alice, { id: 2, username: "bob", playerState: currentTurnPlayer.username === "bob" ? "ACTIVE" : "WAITING", ropesInventory: [] }],
  };
}

function configureHookState(getOutcome = () => "moved", carriedRope = rope) {
  const beforeMatch = createMatch({ inventory: [carriedRope] });
  const afterMatch = createMatch({
    currentTurnPlayer: { username: "bob", playerState: "ACTIVE", climbsThisTurn: 0 },
    aliceState: "WAITING",
    aliceHold: { ...targetHold, isThereAPlayer: true },
    inventory: [],
  });
  const fallenMatch = createMatch({
    currentTurnPlayer: { username: "bob", playerState: "ACTIVE", climbsThisTurn: 0 },
    aliceState: "WAITING",
    inventory: [],
  });
  const beforeBoard = {
    sections: [{ level: 1, stageLeft: { holds: [currentHold, targetHold] }, stageRight: { holds: [] } }],
  };
  const afterBoard = {
    sections: [{ level: 1, stageLeft: { holds: [{ ...currentHold, isThereAPlayer: false, occupiedByUsername: null }, { ...targetHold, isThereAPlayer: true, occupiedByUsername: "alice" }] }, stageRight: { holds: [] } }],
  };
  const beforeRopes = [];
  const afterRopes = [carriedRope];

  useAutoFetchState.mockImplementation((initialValue, url) => {
    const initialData = url.endsWith("/gameboard")
      ? beforeBoard
      : url.endsWith("/ropes") ? beforeRopes : beforeMatch;
    const [data, setData] = React.useState(initialData ?? initialValue);
    const refresh = React.useCallback(async () => {
      const outcome = getOutcome();
      if (outcome === "rejected") return;
      setData(url.endsWith("/gameboard")
        ? (outcome === "fallen" ? beforeBoard : afterBoard)
        : url.endsWith("/ropes") ? afterRopes : (outcome === "fallen" ? fallenMatch : afterMatch));
    }, [url]);
    return [data, setData, refresh];
  });
}

const okResponse = () => ({
  ok: true,
  headers: { get: () => "text/plain" },
  text: async () => "",
});

const originalFetch = global.fetch;

beforeEach(() => {
  mockNavigate.mockReset();
  configureHookState();
  global.fetch = jest.fn().mockResolvedValue(okResponse());
});

afterEach(() => {
  global.fetch = originalFetch;
});

test("refreshes the board and rope inventory after a successful move", async () => {
  render(<MatchPlay />);
  expect(screen.getByText("Inventory 1 / 3")).toBeInTheDocument();

  fireEvent.click(screen.getByTitle(/\[RED\] \(0, 20\)/));

  await waitFor(() => expect(screen.getByText("Inventory 0 / 3")).toBeInTheDocument());
  expect(screen.getByRole("table", { name: "red ropes in the supply" })).toHaveTextContent("15 m");
  expect(screen.getByText("bob's turn")).toBeInTheDocument();
  expect(screen.getByTitle(/\[RED\] \(0, 20\)/)).toHaveTextContent("alice");
  expect(screen.getByTitle(/\[RED\] \(0, 10\)/)).not.toHaveTextContent("alice");
  expect(screen.getByTitle(/\[RED\] \(0, 20\)/)).not.toHaveClass("gameboard-hold--reachable");
  expect(global.fetch).toHaveBeenCalledWith(
    "/api/v1/matches/MATCH01/move",
    expect.objectContaining({
      method: "PUT",
      body: JSON.stringify({ username: "alice", holdId: 2 }),
    }),
  );
});

test("displays server errors and prevents duplicate actions while a request is pending", async () => {
  configureHookState(() => "rejected");
  let resolveRequest;
  global.fetch.mockImplementation(() => new Promise((resolve) => { resolveRequest = resolve; }));
  const errorSpy = jest.spyOn(console, "error").mockImplementation(() => {});
  render(<MatchPlay />);

  const holdButton = screen.getByTitle(/\[RED\] \(0, 20\)/);
  fireEvent.click(holdButton);
  fireEvent.click(holdButton);
  expect(global.fetch).toHaveBeenCalledTimes(1);

  await act(async () => {
    resolveRequest({
      ok: false,
      headers: { get: () => "text/plain" },
      text: async () => "Target hold rejected.",
    });
  });

  expect(await screen.findByText("Target hold rejected.")).toBeInTheDocument();
  expect(screen.getByText("Inventory 1 / 3")).toBeInTheDocument();
  expect(screen.getByText("Your turn", { selector: '[role="status"]' })).toBeInTheDocument();
  expect(screen.queryByRole("table", { name: "red ropes in the supply", hidden: true })).not.toBeInTheDocument();
  expect(screen.getByTitle(/\[RED\] \(0, 10\)/)).toHaveTextContent("alice");
  errorSpy.mockRestore();
});



test("refreshes the turn and returned rope after a rejected move that causes a fall", async () => {
  configureHookState(() => "fallen", { ...rope, length: 5 });
  global.fetch.mockResolvedValue({
    ok: false,
    headers: { get: () => "text/plain" },
    text: async () => "You fell! Your turn has ended.",
  });
  render(<MatchPlay />);
  fireEvent.click(screen.getByTitle(/\[RED\] \(0, 20\)/));

  expect(await screen.findByText("You fell! Your turn has ended.")).toBeInTheDocument();
  expect(screen.getByText("Inventory 0 / 3")).toBeInTheDocument();
  expect(screen.getByText("bob's turn")).toBeInTheDocument();
  expect(screen.getByTitle(/\[RED\] \(0, 10\)/)).toHaveTextContent("alice");
  expect(screen.getByTitle(/\[RED\] \(0, 20\)/)).not.toHaveTextContent("alice");
  expect(screen.getByRole("table", { name: "red ropes in the supply", hidden: true })).toHaveTextContent("5 m");
});
