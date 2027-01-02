"""Execute re-exported APIs through their own public names, with separate observations."""
import re

from library_probes import integers, floats, iterators, variants, program


def primitives(crate, ty):
    # Use associated calls through primitive::T, not the receiver syntax used by
    # the top-level primitive pages. Each path gets a distinct execution.
    integer = not ty.startswith('f')
    groups = integers('std', ty) if integer else floats(crate, ty)
    kind = f'{crate}::primitive::{ty}'
    for name, keys, body in groups:
        if '-constants-' in name:
            continue  # Math constants are module exports, not associated items.
        body = body.replace('std::primitive::', crate + '::primitive::')
        body = body.replace('&7' + ty, '&6' + ty).replace('&0.75' + ty, '&0.625' + ty)
        def associated(match):
            args = 'x)' if match[2] == ')' else 'x, ' + match[2]
            return f'{kind}::{match[1]}({args}'
        body = re.sub(r'\bx\.(\w+)\((.)', associated, body)
        path = f'api/{kind}::'
        ids = [path + key.rsplit('::', 1)[1] for key in keys]
        stem = name.rsplit('-', 1)[0]
        yield f'primitive-{stem}-{crate}.rs', ids, body


def prelude(crate, edition):
    prefix = f'{crate}::prelude::{edition}'
    for name, keys, body in (*variants(crate), *iterators(crate)):
        for module, owner in [('option', 'Option'), ('result', 'Result'), ('iter', 'Iterator')]:
            path = f'{crate}::{module}::{owner}'
            if path not in body:
                continue
            public = prefix + '::' + owner
            body = body.replace(path, public).replace('Option::<u32>::None', f'{prefix}::Option::<u32>::None')
            body = body.replace('1u32..7', '2u32..8').replace('7u32);', '11u32);')
            yield f'{edition}-{name}', [key.replace(path, public) for key in keys], body


def atomics(crate, ty):
    name = 'Atomic' + ty.capitalize()
    setup = f'use {crate}::sync::atomic::{{{name} as A, Ordering::SeqCst as S}}; let mut x = A::new(17{ty});'
    rows = [('new', 'x.load(S)'), ('store', '{ x.store(19,S); x.load(S) }'), ('load', 'x.load(S)'),
            ('swap', 'x.swap(23,S)'), ('compare_exchange', 'x.compare_exchange(23,31,S,S).unwrap()'),
            ('compare_and_swap', 'x.compare_and_swap(31,13,S)'), ('get_mut', '*x.get_mut()')]
    for op in ['add', 'sub', 'min', 'max', 'or', 'xor', 'and', 'nand']:
        rows.append(('fetch_' + op, '{ let old = x.fetch_' + op + '(9,S); emit(old as u128); x.load(S) }'))
    rows.extend([('as_ptr', 'unsafe { *x.as_ptr() }'), ('into_inner', 'x.into_inner()')])
    yield program(crate, 'sync::atomic::' + name, 'values', setup, rows)


def simd(crate):
    setup = f'''use {crate}::arch::x86_64::*;
    let a = unsafe {{ _mm_set_epi32(4, 9, -7, 18) }};
    let b = unsafe {{ _mm_set_epi32(3, 7, 4, -1) }};'''
    groups = {
        'arithmetic': 'add_epi8 add_epi16 add_epi32 add_epi64 sub_epi8 sub_epi16 sub_epi32 sub_epi64 '
                      'adds_epi8 adds_epi16 adds_epu8 adds_epu16 subs_epi8 subs_epi16 subs_epu8 subs_epu16',
        'compare': 'cmpeq_epi8 cmpeq_epi16 cmpeq_epi32 cmpgt_epi8 cmpgt_epi16 cmpgt_epi32 '
                   'cmplt_epi8 cmplt_epi16 cmplt_epi32 max_epi16 min_epi16 max_epu8 min_epu8',
        'logical': 'and_si128 or_si128 xor_si128 andnot_si128',
        'interleave': 'unpackhi_epi8 unpackhi_epi16 unpackhi_epi32 unpackhi_epi64 '
                      'unpacklo_epi8 unpacklo_epi16 unpacklo_epi32 unpacklo_epi64',
        'multiply': 'mulhi_epi16 mulhi_epu16 mullo_epi16 mul_epu32',
        'add-products': 'madd_epi16',
        'averages': 'avg_epu8 avg_epu16',
        'differences': 'sad_epu8',
    }
    for group, calls in groups.items():
        rows = [('_mm_' + op, 'unsafe { core::mem::transmute::<__m128i,u128>(_mm_' + op + '(a,b)) }')
                for op in calls.split()]
        yield program(crate, 'arch::x86_64', group, setup, rows)


def probes():
    for crate in ['core', 'std']:
        for ty in 'u8 i8 u16 i16 u32 i32 u64 i64 u128 i128 usize isize f32 f64'.split():
            yield from primitives(crate, ty)
            if ty[0] != 'f' and '128' not in ty:
                yield from atomics(crate, ty)
        for edition in ['v1', 'rust_2015', 'rust_2018', 'rust_2021', 'rust_2024']:
            yield from prelude(crate, edition)
        yield from simd(crate)
