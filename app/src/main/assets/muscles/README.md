# Interactive muscle map assets

`front.svg` and `back.svg` contain 89 independent path regions adapted from
[`vulovix/body-muscles`](https://github.com/vulovix/body-muscles), revision
`15c8085ee97cb94c51f92c75224416b15f955b5c`.

The original paths use one 70-by-100 coordinate plane for both views. The
bundled files keep the original geometry and use separate view boxes: `0 0 35
100` for the front and `35 0 35 100` for the back. Each source region retains
its source ID and maps to an app muscle ID using `data-muscle-id`.

Some selectable body regions that are not muscles (head, face, hands, feet,
elbows, and knees) map to their nearest app muscle category so the existing
exercise model can store them. The front map includes neck, serratus anterior,
and hip flexor categories in addition to the original app groups.

The source repository is licensed under Apache-2.0. Its `LICENSE` and `NOTICE`
are bundled under `../licenses/body-muscles/` for distribution compliance.
