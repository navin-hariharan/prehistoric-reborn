#!/usr/bin/env python3
"""Codemod (Minecraft 1.21.2+ render states): the model templates (tools/model_generator/*.tpl) and the models emitted
from them (client/model/*Model.java) - the same edit on both, as re-emitting would give.

  * extend client.version.PrModel (HierarchicalModel on 1.21.1; an EntityModel of PrRenderState from 1.21.2), call
    super(root);
  * root() only below 1.21.2 (Model#root is final there);
  * renderToBuffer's override becomes draw() (Model#renderToBuffer is final from 1.21.2; the layers call draw()), with a
    renderToBuffer override calling it below 1.21.2;
  * from 1.21.2: saveState / loadState put the switches the renderer sets each frame (distance, camouflage, feathers)
    into the render state and back (the model is shared and drawn later).

    python3 tools/multiversion/codemods/models_render_state.py [--check]
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
FILES = sorted((ROOT / "tools/model_generator").glob("*.tpl")) + sorted(
    (ROOT / "versions/1.21.1/common/src/main/java/com/prehistoricreborn/client/model").glob("*Model.java"))

RENDER_SIG = "public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {"


def convert(s: str, name: str) -> str:
    if "extends PrModel<T>" in s:
        return s
    assert "extends HierarchicalModel<T>" in s, name
    s = s.replace("import net.minecraft.client.model.HierarchicalModel;\n", "")
    s = s.replace("import com.mojang.blaze3d.vertex.PoseStack;\n",
                  "import com.mojang.blaze3d.vertex.PoseStack;\nimport com.prehistoricreborn.client.version.PrModel;\n", 1)
    assert "import com.prehistoricreborn.client.version.PrModel;" in s, name
    s = s.replace("extends HierarchicalModel<T>", "extends PrModel<T>")
    s, n = re.subn(r"(\(ModelPart root\) \{\n)(        this\.rootPart = root;)", r"\1        super(root);\n\2", s)
    assert n == 1, (name, "constructor")
    old_root = "    @Override\n    public ModelPart root() {\n        return this.rootPart;\n    }\n"
    assert old_root in s, (name, "root")
    s = s.replace(old_root, "    //#if MC < 12102\n" + old_root + "    //#endif\n")
    # renderToBuffer -> draw
    i = s.index("    @Override\n    " + RENDER_SIG)
    j = s.index("\n    }\n", i) + len("\n    }\n")
    body = s[i:j]
    body = body.replace("    @Override\n    " + RENDER_SIG,
                        "    /** Draws the model (the glow pass only the glowing parts, far off without the teeth...): the layers call this. */\n"
                        "    public void draw(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {")
    body = body.replace("super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, color);",
                        "this.rootPart.render(poseStack, buffer, packedLight, packedOverlay, color);")
    camo = "private float camo;" in s
    feathers = "public void showFeathers(boolean show)" in s
    save = ["state.distant = this.distant;"]
    load = ["this.distant = state.distant;", "this.glowPass = false;"]
    if camo:
        save += ["state.camo = this.camo;", "state.camoTint = this.camoTint;"]
        load += ["this.camo = state.camo;", "this.camoTint = state.camoTint;"]
        if "private boolean camoPass;" in s:
            load += ["this.camoPass = false;"]
    if feathers:
        save += ["state.feathers = this.feathers.length == 0 || this.feathers[0].visible;"]
        load += ["this.showFeathers(state.feathers);"]
    load += ["for (ModelPart p : this.teeth) p.skipDraw = state.distant;      // (vanilla draws the model: not through draw())"]
    extra = ("\n    //#if MC < 12102\n"
             "    @Override\n"
             "    " + RENDER_SIG + "\n"
             "        this.draw(poseStack, buffer, packedLight, packedOverlay, color);\n"
             "    }\n"
             "    //#else\n"
             "    //$$ /** Minecraft 1.21.2+: the switches the renderer set this frame, kept in the render state (the model is shared). */\n"
             "    //$$ @Override\n"
             "    //$$ public void saveState(com.prehistoricreborn.client.version.PrRenderState state) {\n"
             + "".join(f"    //$$     {x}\n" for x in save) +
             "    //$$ }\n"
             "    //$$\n"
             "    //$$ @Override\n"
             "    //$$ protected void loadState(com.prehistoricreborn.client.version.PrRenderState state) {\n"
             + "".join(f"    //$$     {x}\n" for x in load) +
             "    //$$ }\n"
             "    //#endif\n")
    s = s[:i] + body + extra + s[j:]
    return s


def main(argv):
    check = "--check" in argv
    changed = 0
    for p in FILES:
        s = p.read_text(encoding="utf-8")
        t = convert(s, p.name)
        if t != s:
            changed += 1
            if not check:
                p.write_text(t, encoding="utf-8")
    print(f"{changed} file(s) {'to convert' if check else 'converted'} of {len(FILES)}")
    return 1 if check and changed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
