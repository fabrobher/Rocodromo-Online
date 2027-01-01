import { act, fireEvent, render, screen } from "@testing-library/react";
import MatchLobby from "./MatchLobby";
import useAutoFetchState from "../util/useAutoFetchState";

const mockNavigate = jest.fn();
jest.mock("react-router-dom", () => ({
  ...jest.requireActual("react-router-dom"),
  useNavigate: () => mockNavigate,
  useParams: () => ({ code: "MATCH01" }),
}));
jest.mock("jwt-decode", () => ({
  __esModule: true,
  default: () => ({ sub: "alice" }),
}));
jest.mock("../services/token.service", () => ({
  __esModule: true,
  default: { getLocalAccessToken: () => "test-token" },
}));
jest.mock("../util/useAutoFetchState", () => jest.fn());

const readyMatch = {
  name: "Test match",
  isPublic: true,
  players: [
    { id: 1, username: "alice", lobbyState: "READY" },
    { id: 2, username: "bob", lobbyState: "READY" },
  ],
};

const originalFetch = global.fetch;

beforeEach(() => {
  jest.useFakeTimers();
  mockNavigate.mockReset();
  global.fetch = jest.fn().mockResolvedValue({ ok: true });
  useAutoFetchState.mockReturnValue([readyMatch, jest.fn(), jest.fn()]);
});

afterEach(() => {
  jest.useRealTimers();
  global.fetch = originalFetch;
});

test("starts the match when every player is ready", async () => {
  render(<MatchLobby />);

  await act(async () => {
    await Promise.resolve();
    await Promise.resolve();
  });

  expect(global.fetch).toHaveBeenCalledWith("/api/v1/matches/MATCH01/initializeTurn", expect.objectContaining({ method: "PUT" }));
  expect(global.fetch).toHaveBeenCalledWith("/api/v1/matches/start/MATCH01", expect.objectContaining({ method: "PUT" }));
  expect(screen.getByRole("status")).toHaveTextContent("La partida empieza en 5 s");
});

test("counts down in the lobby and navigates to the game when the countdown ends", async () => {
  render(<MatchLobby />);

  await act(async () => {
    await Promise.resolve();
    await Promise.resolve();
  });

  for (let second = 0; second < 5; second++) {
    await act(async () => {
      jest.advanceTimersByTime(1000);
      await Promise.resolve();
    });
  }

  expect(mockNavigate).toHaveBeenCalledWith("/matches/MATCH01/play");
});

test("shows a clear error if updating the ready status fails", async () => {
  global.fetch.mockRejectedValueOnce(new Error("network unavailable"));
  useAutoFetchState.mockReturnValue([
    { ...readyMatch, players: readyMatch.players.map((player) => ({ ...player, lobbyState: player.username === "alice" ? "NOT_READY" : "READY" })) },
    jest.fn(),
    jest.fn(),
  ]);
  const errorSpy = jest.spyOn(console, "error").mockImplementation(() => {});
  render(<MatchLobby />);

  fireEvent.click(screen.getByRole("button", { name: "Ready" }));

  expect(await screen.findByRole("alert")).toHaveTextContent("No se pudo actualizar tu estado");
  errorSpy.mockRestore();
});


test.each([[readyMatch.players.slice(0, 1)], [readyMatch.players.map((player, index) => index === 1 ? { ...player, lobbyState: "NOT_READY" } : player)]])(
  "does not start while the lobby is incomplete (%j)", async (players) => {
    useAutoFetchState.mockReturnValue([{ ...readyMatch, players }, jest.fn(), jest.fn()]);
    render(<MatchLobby />);
    await act(async () => { jest.advanceTimersByTime(6000); });
    expect(global.fetch).not.toHaveBeenCalled();
    expect(mockNavigate).not.toHaveBeenCalled();
  }
);
