package io.github.n1ming.iceworld.bow;

import io.github.n1ming.iceworld.client.PhotonTimeline;

final class CrystalVfx {
    private CrystalVfx() {}
    static void receive(CrystalBow.Flash f) {
        PhotonTimeline.arrow(f.id(), f.at(), f.velocity(), f.hit(), f.full());
    }
}
