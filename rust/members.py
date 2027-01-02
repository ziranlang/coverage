"""Extract stable member paths and their original Rust 1.95 rustdoc anchors."""

import re
from collections.abc import Iterator

from lxml.html import fromstring


_MEMBER = re.compile(
    r"(?:method|tymethod|associatedconstant|associatedtype|structfield|variant)"
    r"\.(\w+)(?:\.field\.(\w+))?(?:-\d+)?"
)


def _unstable(info):
    return (
        info is not None
        and 'item-info' in info.classes
        and any('unstable' in child.classes for child in info)
    )


def members(html: str) -> Iterator[tuple[str, str]]:
    """Yield each relative Rust path once, keeping its first stable anchor."""
    if not html.strip():
        return
    main = fromstring(html).get_element_by_id('main-content', None)
    if main is None:
        return

    # Field stability notices are also direct children of main-content.
    for child in main:
        if child.get('id', '').startswith('structfield.'):
            break
        if _unstable(child):
            return

    seen = set()
    for group in main:
        # Only these containers declare members. Deref and trait implementation
        # lists also contain method anchors, sometimes with identical names.
        if group.get('id', '').startswith('structfield.'):
            items = (group,)
        elif 'variants' in group.classes or 'methods' in group.classes:
            items = group.iter('section', 'span')
        elif group.get('id') == 'implementations-list':
            items = group.iter('section')
        else:
            continue

        for item in items:
            anchor = item.get('id', '')
            match = _MEMBER.fullmatch(anchor)
            if not match or _unstable(item.getnext()):
                continue
            name, field = match.groups()
            if field:
                if name not in seen:  # The containing variant is unstable.
                    continue
                name = f'{name}::{field}'
            # Rustdoc numbers repeated anchors for specialized inherent impls.
            if name not in seen:
                seen.add(name)
                yield name, anchor
