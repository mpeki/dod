import { renderHook } from "@testing-library/react";
import type { AxiosInstance } from "axios";
import type { PropsWithChildren } from "react";
import { useAlchemistService } from "./alchemist.service";
import { AxiosContext } from "./axios/AxiosContext";

test("the shop sends only the buyer and potion, and propagates stale stock conflicts", async () => {
  const offers = [{ itemKey: "gul.mennon", quantity: 1, price: 12 }];
  const conflict = { response: { status: 409 } };
  const get = jest.fn().mockResolvedValue({ data: offers });
  const post = jest.fn().mockRejectedValueOnce(conflict);
  const api = { get, post } as unknown as AxiosInstance;
  const { result } = renderHook(useAlchemistService, {
    wrapper: ({ children }: PropsWithChildren) => (
      <AxiosContext.Provider value={api}>{children}</AxiosContext.Provider>
    )
  });

  await expect(result.current.getOffers()).resolves.toEqual(offers);
  expect(get).toHaveBeenCalledWith("/alchemist/offers");
  await expect(result.current.purchase("buyer", "gul.mennon")).rejects.toBe(conflict);
  expect(post).toHaveBeenCalledWith("/alchemist/trades", { buyerId: "buyer", itemKey: "gul.mennon" });
});
