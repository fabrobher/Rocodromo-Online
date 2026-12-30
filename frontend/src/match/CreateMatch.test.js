import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes, useParams } from "react-router-dom";
import { rest } from "msw";
import { server } from "../mocks/server";
import CreateMatch from "./CreateMatch";

function Lobby() {
  const { code } = useParams();
  return <h1>Lobby {code}</h1>;
}

test.each([true, false])("creating a match opens its lobby (public: %s)", async (isPublic) => {
  server.use(rest.post("*/api/v1/matches/create", async (req, res, ctx) => {
    const match = await req.json();
    return res(ctx.status(201), ctx.json({ ...match, code: isPublic ? "public-code" : "private-code" }));
  }));

  render(
    <MemoryRouter initialEntries={["/matches/create"]}>
      <Routes>
        <Route path="/matches/create" element={<CreateMatch />} />
        <Route path="/matches/:code/lobby" element={<Lobby />} />
      </Routes>
    </MemoryRouter>
  );

  fireEvent.change(screen.getByPlaceholderText("Match title"), { target: { value: "New match" } });
  if (isPublic) {
    fireEvent.click(screen.getByRole("checkbox", { name: "Public" }));
  } else {
    fireEvent.change(screen.getByPlaceholderText("Secret join code"), { target: { value: "private-code" } });
  }
  fireEvent.click(screen.getByRole("button", { name: "Save" }));

  expect(await screen.findByRole("heading", { name: isPublic ? "Lobby public-code" : "Lobby private-code" })).toBeInTheDocument();
});
