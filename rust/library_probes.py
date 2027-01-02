"""Generate assigned calls with one observable output per public item."""

EMIT = '''unsafe extern "C" { fn putchar(c: i32) -> i32; }
fn emit(mut value: u128) {
    let mut i = 0;
    while i < 32 {
        unsafe { putchar(65 + (value & 15) as i32); }
        value >>= 4;
        i += 1;
    }
    unsafe { putchar(10); }
}
'''


def program(crate, owner, group, setup, expressions):
    lines = [EMIT, 'fn main() {', setup]
    keys = []
    for name, expr in expressions:
        keys.append(f'api/{crate}::{owner}::{name}')
        lines.append(f'    emit(({expr}) as u128);')
    lines.append('}')
    target = 'std' if crate == 'alloc' else crate
    return f'{owner.replace("::", "-")}-{group}-{target}.rs', keys, '\n'.join(lines) + '\n'


def methods(calls, suffix=''):
    return [(call.split('(')[0], 'x.' + call + suffix) for call in calls.split()]


def integers(crate, ty):
    signed = ty.startswith('i')
    other = 'unsigned' if signed else 'signed'
    kind = f'{crate}::primitive::{ty}'
    setup = f'    let x: {kind} = unsafe {{ core::ptr::read_volatile(&7{ty}) }};'
    groups = {
        'bounds': [(name, f'{kind}::{name}') for name in ['MIN', 'MAX', 'BITS']] + [
            ('max_value', f'{kind}::max_value()'), ('min_value', f'{kind}::min_value()'),
            ('from_be', f'{kind}::from_be(x)'), ('from_le', f'{kind}::from_le(x)')],
        'strict': methods('strict_add(12) strict_sub(4) strict_mul(5) strict_div(3) strict_rem(4) '
                          'strict_pow(2) strict_div_euclid(4) strict_rem_euclid(3) strict_shl(2) '
                          'strict_shr(1) unbounded_shl(4) unbounded_shr(2) saturating_div(2) '
                          'saturating_pow(4) wrapping_div(3) wrapping_rem(4) wrapping_pow(5) '
                          'wrapping_rem_euclid(3) wrapping_div_euclid(4) pow(2) midpoint(23)'),
        'checked': methods('checked_add(6) checked_div(3) checked_div_euclid(4) checked_mul(9) '
                           'checked_pow(2) checked_rem(3) checked_rem_euclid(4) checked_shl(1) '
                           'checked_shr(2) checked_sub(5) checked_neg()', '.unwrap_or(17)'),
        'mixed': methods(' '.join(f'{mode}_{op}_{other}(3)' for mode in
                         ['wrapping', 'saturating', 'strict'] for op in ['add', 'sub'])) +
                 methods(f'checked_add_{other}(3) checked_sub_{other}(4)', '.unwrap_or(9)'),
        'logs': methods('ilog(3) ilog2() ilog10()') +
                methods('checked_ilog(3) checked_ilog2() checked_ilog10()', '.unwrap_or(9)'),
        'sign': methods('abs() unsigned_abs() wrapping_abs() signum() strict_abs() strict_neg() '
                        'saturating_abs() saturating_neg() is_positive() is_negative() cast_unsigned()'
                        if signed else 'cast_signed() is_power_of_two() next_power_of_two() '
                        'next_multiple_of(5) is_multiple_of(7) div_ceil(3)'),
        'safe-operands': [(f'unchecked_{op}', f'unsafe {{ x.unchecked_{op}(2) }}')
                          for op in ('add', 'sub', 'mul', 'shl', 'shr')],
    }
    if crate == 'std':
        groups['bits'] = methods('count_ones() count_zeros() leading_zeros() leading_ones() '
                                 'trailing_zeros() trailing_ones() rotate_left(3) rotate_right(5) '
                                 'swap_bytes() reverse_bits() to_be() to_le() wrapping_add(96) '
                                 'wrapping_sub(99) wrapping_mul(7) wrapping_neg() wrapping_shl(9) '
                                 'wrapping_shr(3) saturating_add(96) saturating_sub(99) '
                                 'saturating_mul(7) abs_diff(100) div_euclid(7) rem_euclid(7)')
    groups['sign'] += (methods('checked_abs()', '.unwrap_or(9)') +
                       [('unchecked_neg', 'unsafe { x.unchecked_neg() }')] if signed else
                       methods('checked_next_multiple_of(5) checked_next_power_of_two()', '.unwrap_or(9)'))
    yield program(crate, ty, 'roots', setup, methods('isqrt()') + (
        methods('checked_isqrt()', '.unwrap_or(9)') if signed else []))
    pairs = ['div_euclid(3)', 'rem_euclid(4)', 'pow(3)', f'add_{other}(2)', f'sub_{other}(3)']
    if signed:
        pairs.append('abs()')
    if crate == 'std':
        pairs += 'add(9) sub(22) mul(101) neg() shl(129) shr(131) div(3) rem(7)'.split()
    groups['pairs'] = [('overflowing_' + call.split('(')[0],
                        '{ let (v, flag) = x.overflowing_' + call + '; emit(flag as u128); v }')
                       for call in pairs]
    for group, members in [('arithmetic', ['bounds', 'strict', 'checked', 'mixed']),
                           ('operators', ['logs', 'sign', 'safe-operands', 'pairs', 'bits'])]:
        yield program(crate, ty, group, setup, [row for k in members for row in groups.get(k, [])])


def floats(crate, ty):
    kind = f'{crate}::primitive::{ty}'
    setup = f'    let x: {kind} = unsafe {{ core::ptr::read_volatile(&0.75{ty}) }};'
    yield program(crate, ty, 'bounds', setup,
                  [(n, f'{kind}::{n}') for n in 'DIGITS MANTISSA_DIGITS MAX_10_EXP MAX_EXP MIN_10_EXP MIN_EXP RADIX'.split()] +
                  [(n, f'{kind}::{n}.to_bits()') for n in 'EPSILON MAX MIN MIN_POSITIVE INFINITY NEG_INFINITY NAN'.split()])
    yield program(crate, ty, 'constants', setup,
                  [('consts::' + n, f'{crate}::{ty}::consts::{n}.to_bits()') for n in
                   'E FRAC_1_PI FRAC_1_SQRT_2 FRAC_2_PI FRAC_2_SQRT_PI FRAC_PI_2 FRAC_PI_3 FRAC_PI_4 FRAC_PI_6 FRAC_PI_8 LN_10 LN_2 LOG10_2 LOG10_E LOG2_10 LOG2_E PI SQRT_2 TAU'.split()])
    yield program(crate, ty, 'class', setup, methods('is_finite() is_infinite() is_nan() is_normal() '
                  'is_sign_negative() is_sign_positive() is_subnormal() to_bits()'))
    yield program(crate, ty, 'roundtrip', setup, methods('abs() clamp(0.1,0.5) copysign(-1.0) max(1.0) '
                  'min(0.25) midpoint(1.25) next_down() next_up() recip() signum() to_degrees() to_radians()', '.to_bits()'))
    if crate == 'std':
        yield program(crate, ty, 'cube-root', setup, methods('cbrt()', '.to_bits()'))
        yield program(crate, ty, 'decimal-log', setup, methods('log10()', '.to_bits()'))
        yield program(crate, ty, 'transcendental', setup, methods('acos() asin() atan() atan2(0.25) '
                      'ceil() cos() cosh() exp() exp2() exp_m1() floor() fract() hypot(0.5) '
                      'ln() ln_1p() log2() round() round_ties_even() sin() sinh() sqrt() '
                      'tan() tanh() trunc()', '.to_bits()'))


def library_probes():
    for crate in ['core', 'std']:
        for ty in ['u8', 'i8', 'u16', 'i16', 'u32', 'i32', 'u64', 'i64', 'u128', 'i128', 'usize', 'isize']:
            yield from integers(crate, ty)
        for ty in ['f32', 'f64']:
            yield from floats(crate, ty)
        yield from sequences(crate)
        yield from variants(crate)
        yield from iterators(crate)
    yield from standard()


def sequences(crate):
    yield program(crate, 'str', 'text', f'let x: &{crate}::primitive::str = "  abc abc ";',
                  methods('len() is_empty() is_ascii() is_char_boundary(3) floor_char_boundary(2) '
                          'ceil_char_boundary(4) starts_with("a") ends_with("c") contains("ab") '
                          'eq_ignore_ascii_case("ABC")') +
                  methods('trim() trim_end() trim_start() trim_ascii() trim_ascii_start() trim_ascii_end() '
                          'trim_left() trim_right() as_bytes()', '.len()') +
                  methods('find("ab") rfind("ab")', '.unwrap_or(20)') +
                  methods('split("b") rsplit("b") splitn(2,"b") rsplitn(2,"b") split_inclusive("b") '
                          'matches("ab") rmatches("ab") split_whitespace() split_ascii_whitespace() '
                          'lines() chars() bytes() char_indices() encode_utf16()', '.count()'))
    yield program(crate, 'slice', 'items', f'let x: &[{crate}::primitive::u8] = &[2, 3, 7, 11, 13, 17];',
                  methods('len() is_empty() is_ascii() is_sorted() contains(&7) starts_with(&[2,3]) '
                          'ends_with(&[17]) partition_point(|v|*v<10)') +
                  methods('binary_search(&11) binary_search_by(|v|v.cmp(&7)) binary_search_by_key(&13,|v|*v)', '.unwrap_or(99)') +
                  methods('chunks(2) rchunks(2) chunks_exact(2) rchunks_exact(2) windows(3) iter() '
                          'split(|v|*v==7) rsplit(|v|*v==3) split_inclusive(|v|*v==13) '
                          'splitn(2,|v|*v==7) rsplitn(2,|v|*v==3)', '.count()') +
                  [(n, '*' + e) for n, e in methods('first() last() get(2)', '.unwrap()')] +
                  [('split_at', 'x.split_at(2).1[0]'), ('split_first', '*x.split_first().unwrap().0'),
                   ('split_last', '*x.split_last().unwrap().0'), ('get_unchecked', 'unsafe { *x.get_unchecked(3) }')])
    yield program(crate, 'char', 'character', f"let x: {crate}::primitive::char = 'A';",
                  methods('is_ascii() is_alphabetic() is_alphanumeric() is_control() is_lowercase() '
                          'is_uppercase() is_whitespace() is_numeric() is_digit(16) len_utf8() len_utf16() '
                          'is_ascii_digit() is_ascii_hexdigit() is_ascii_punctuation() is_ascii_graphic() '
                          'is_ascii_control() is_ascii_whitespace() is_ascii_lowercase() is_ascii_uppercase() '
                          'is_ascii_alphabetic() is_ascii_alphanumeric() to_ascii_lowercase() to_ascii_uppercase()') +
                  methods('to_digit(16)', '.unwrap()') +
                  methods('escape_debug() escape_default() escape_unicode() to_lowercase() to_uppercase()', '.count()'))


def variants(crate):
    yield program(crate, 'option::Option', 'values', f'let x = {crate}::option::Option::Some(7u32);',
                  methods('is_some() is_none() is_some_and(|v|v>3) is_none_or(|v|v==2) unwrap() '
                          'unwrap_or(99) unwrap_or_else(||8) unwrap_or_default() expect("value") '
                          'map_or(9,|v|v+3) map_or_else(||9,|v|v+4)') +
                  methods('map(|v|v+1) and(Some(2)) and_then(|v|Some(v+2)) or(None) or_else(||None) '
                          'xor(None) filter(|v|*v>2) ok_or(0) ok_or_else(||1)', '.unwrap()') +
                  [('Some', 'x.unwrap()'), ('None', 'Option::<u32>::None.unwrap_or(3)'),
                   ('zip', 'x.zip(Some(5)).unwrap().1'), ('flatten', 'Some(x).flatten().unwrap()'),
                   ('as_slice', 'x.as_slice()[0]'), ('as_ref', '*x.as_ref().unwrap()'),
                   ('iter', '*x.iter().next().unwrap()'), ('unwrap_unchecked', 'unsafe { x.unwrap_unchecked() }')])
    yield program(crate, 'result::Result', 'values', f'let x: {crate}::result::Result<u32,u32> = Ok(7);',
                  methods('is_ok() is_err() is_ok_and(|v|v>3) is_err_and(|v|v==2) unwrap() '
                          'unwrap_or(9) unwrap_or_else(|_|8) unwrap_or_default() expect("ok") '
                          'map_or(9,|v|v+3) map_or_else(|_|9,|v|v+4)') +
                  methods('map(|v|v+1) map_err(|v|v+1) and(Ok(2)) and_then(|v|Ok(v+2)) or(Err(8)) '
                          'or_else(|_|Err(1)) ok()', '.unwrap()') +
                  [('Ok', 'x.unwrap()'),
                   ('err', 'x.err().unwrap_or(42)'), ('as_ref', '*x.as_ref().unwrap()'),
                   ('iter', '*x.iter().next().unwrap()'), ('unwrap_unchecked', 'unsafe { x.unwrap_unchecked() }')])
    yield program(crate, 'result::Result', 'error', '',
                  [('Err', f'{crate}::result::Result::<u32,u32>::Err(2).unwrap_err()')])


def iterators(crate):
    # Use UFCS so each call resolves through the public trait path being measured.
    for group, calls in [
        ('adapters', 'count() map(|v|v+1).sum::<u32>() filter(|v|*v>3).count() '
         'filter_map(|v|Some(v+1)).count() enumerate().last().unwrap().0 '
         'skip(2).sum::<u32>() take(3).sum::<u32>() step_by(2).sum::<u32>() '
         'chain(7u32..10).sum::<u32>() zip(3u32..9).last().unwrap().1 '
         'cycle().take(9).sum::<u32>() rev().next().unwrap() fuse().count() '
         'skip_while(|v|*v<3).count() take_while(|v|*v<4).count() '
         'map_while(|v|Some(v+1)).count() inspect(|_|{}).count() peekable().count()'),
        ('reductions', 'sum::<u32>() product::<u32>() fold(0,|a,b|a+b) reduce(|a,b|a+b).unwrap() '
         'last().unwrap() max().unwrap() min().unwrap() min_by_key(|x|7-*x).unwrap() '
         'max_by_key(|x|7-*x).unwrap() is_sorted() is_sorted_by_key(|x|x) '
         'eq(1u32..7) ne(2u32..8) lt(2u32..8) le(2u32..8) gt(2u32..8) ge(2u32..8) size_hint().0'),
        ('search', 'next().unwrap() nth(3).unwrap() find(|v|*v>3).unwrap() '
         'find_map(|v|Some(v*3)).unwrap() position(|v|v==4).unwrap() '
         'rposition(|v|v<5).unwrap() all(|v|v<9) any(|v|v==3)')]:
        rows = []
        for call in calls.split():
            method, rest = call.split('(', 1)
            arg = '&mut (1u32..7)' if group == 'search' else '&(1u32..7)' if method == 'size_hint' else '1u32..7'
            comma = '' if rest.startswith(')') else ', '
            rows.append((method.split('::')[0], f'I::{method}({arg}{comma}{rest}'))
        yield program(crate, 'iter::Iterator', group, f'use {crate}::iter::Iterator as I;', rows)


def standard():
    for crate in ['std', 'alloc']:
        setup = f'extern crate alloc; use {crate}::vec::Vec; let mut x = Vec::<u32>::with_capacity(12);'
        yield program(crate, 'vec::Vec', f'items-{crate}', setup, [
            ('new', 'Vec::<u32>::new().len()'), ('with_capacity', 'x.capacity()'), ('is_empty', 'x.is_empty()'),
            ('push', '{ x.push(5); x[0] }'), ('insert', '{ x.insert(0, 2); x[0] }'), ('len', 'x.len()'),
            ('extend_from_slice', '{ x.extend_from_slice(&[7, 11, 13]); x[4] }'),
            ('as_slice', 'x.as_slice()[1]'), ('as_mut_slice', 'x.as_mut_slice()[2]'),
            ('as_ptr', 'unsafe { *x.as_ptr() }'), ('as_mut_ptr', 'unsafe { *x.as_mut_ptr() }'),
            ('remove', 'x.remove(1)'), ('swap_remove', 'x.swap_remove(1)'), ('pop', 'x.pop().unwrap()'),
            ('resize', '{ x.resize(5, 7); x[4] }'), ('dedup', '{ x.dedup(); x.len() }'),
            ('truncate', '{ x.truncate(2); x.len() }'), ('clear', '{ x.clear(); x.len() }')])
        for name in (['rc::Rc', 'sync::Arc']):
            setup = f'extern crate alloc; use {crate}::{name} as R; let mut x = R::new(7u32);'
            yield program(crate, name, f'shared-{crate}', setup, [
                ('new', '*x'), ('as_ptr', 'unsafe { *R::as_ptr(&x) }'), ('strong_count', 'R::strong_count(&x)'),
                ('weak_count', 'R::weak_count(&x)'), ('ptr_eq', 'R::ptr_eq(&x, &x)'),
                ('downgrade', '*R::downgrade(&x).upgrade().unwrap()'), ('get_mut', '*R::get_mut(&mut x).unwrap()'),
                ('make_mut', '*R::make_mut(&mut x)'), ('try_unwrap', 'R::try_unwrap(x).ok().unwrap()')])
    for crate in ['core', 'std']:
        yield program(crate, 'cell::Cell', 'interior', f'let mut x = {crate}::cell::Cell::new(7u32);', [
            ('new', 'x.get()'), ('get', 'x.get()'), ('set', '{ x.set(12); x.get() }'), ('replace', 'x.replace(9)'),
            ('get_mut', '*x.get_mut()'), ('as_ptr', 'unsafe { *x.as_ptr() }'), ('take', 'x.take()'),
            ('into_inner', 'x.into_inner()')])
        yield program(crate, 'time::Duration', 'units', f'use {crate}::time::Duration as D; let x = D::new(3,234567890);',
                      methods('as_secs() as_millis() as_micros() as_nanos() subsec_millis() subsec_micros() subsec_nanos() is_zero()') +
                      [(name, f'D::{name}(13).as_nanos()') for name in
                       'from_secs from_millis from_micros from_nanos from_hours from_mins'.split()] +
                      [('new', 'x.as_nanos()'), ('MAX', 'D::MAX.as_secs()'), ('ZERO', 'D::ZERO.as_nanos()')] +
                      methods('saturating_add(x) saturating_sub(x) saturating_mul(3) abs_diff(D::ZERO)', '.as_nanos()') +
                      methods('checked_add(x) checked_sub(x) checked_div(3) checked_mul(5)', '.unwrap().as_nanos()'))
        yield program(crate, 'net::Ipv4Addr', 'address', f'use {crate}::net::Ipv4Addr as A; let x = A::new(192,168,1,2);',
                      methods('is_broadcast() is_documentation() is_link_local() is_loopback() is_multicast() is_private() is_unspecified() to_bits()') +
                      [('new', 'x.octets()[0]'), ('octets', 'x.octets()[1]'), ('from_bits', 'A::from_bits(42).to_bits()'),
                       ('to_ipv6_mapped', 'x.to_ipv6_mapped().to_bits()'), ('to_ipv6_compatible', 'x.to_ipv6_compatible().to_bits()')] +
                      [(name, f'A::{name}.to_bits()') for name in ['BROADCAST', 'LOCALHOST', 'UNSPECIFIED']])
    yield program('std', 'path::Path', 'files', 'use std::path::Path; let x = Path::new("alpha/docs/readme.txt");', [
        ('new', 'x.as_os_str().len()'), ('is_absolute', 'x.is_absolute()'), ('is_relative', 'x.is_relative()'),
        ('has_root', 'x.has_root()'), ('as_os_str', 'x.as_os_str().len()'), ('to_str', 'x.to_str().unwrap().len()'),
        ('file_name', 'x.file_name().unwrap().len()'), ('file_stem', 'x.file_stem().unwrap().len()'),
        ('extension', 'x.extension().unwrap().len()'), ('parent', 'x.parent().unwrap().as_os_str().len()'),
        ('starts_with', 'x.starts_with("alpha")'), ('ends_with', 'x.ends_with("readme.txt")'),
        ('ancestors', 'x.ancestors().count()'), ('components', 'x.components().count()'), ('iter', 'x.iter().count()')])
    yield program('std', 'env', 'variables', 'use std::env as e;', [
        ('var', 'e::var("ZIRAN_COVERAGE_ABSENT_7419").is_err()'),
        ('var_os', 'e::var_os("ZIRAN_COVERAGE_ABSENT_7419").is_none()'),
        ('current_dir', 'e::current_dir().unwrap().is_absolute()'), ('temp_dir', 'e::temp_dir().is_absolute()'),
        ('split_paths', 'e::split_paths("alpha:beta").count()')])
    yield program('std', 'fs', 'metadata', 'use std::fs as f;', [
        ('exists', 'f::exists(".").unwrap()'), ('metadata', 'f::metadata(".").unwrap().is_dir()'),
        ('symlink_metadata', 'f::symlink_metadata(".").unwrap().is_dir()'),
        ('canonicalize', 'f::canonicalize(".").unwrap().is_absolute()')])
    yield program('std', 'io::Cursor', 'bytes', 'let mut x = std::io::Cursor::new([2u8,3,5]);', [
        ('new', 'x.get_ref()[0]'), ('position', 'x.position()'), ('set_position', '{x.set_position(2); x.position()}'),
        ('get_ref', 'x.get_ref()[1]'), ('get_mut', 'x.get_mut()[2]'), ('into_inner', 'x.into_inner()[0]')])
    yield program('std', 'collections::HashMap', 'mapping', 'use std::collections::HashMap; let mut x = HashMap::new();', [
        ('new', 'x.len()'), ('is_empty', 'x.is_empty()'), ('insert', 'x.insert(2u32, 3u32).is_none()'),
        ('get', '*x.get(&2).unwrap()'), ('get_mut', '*x.get_mut(&2).unwrap()'), ('len', 'x.len()'),
        ('contains_key', 'x.contains_key(&2)'), ('keys', '*x.keys().next().unwrap()'),
        ('values', '*x.values().next().unwrap()'), ('iter', '*x.iter().next().unwrap().1'),
        ('remove', 'x.remove(&2).unwrap()'), ('clear', '{ x.insert(5,6); x.clear(); x.len() }')])
    yield program('std', 'fmt', 'display', 'use std::fmt;', [
        ('format', 'fmt::format(format_args!("{}", 127)).as_bytes()[1]'),
        ('write', '{let mut s = String::new(); fmt::write(&mut s, format_args!("{:x}", 27)).unwrap(); s.as_bytes()[1]}')])
