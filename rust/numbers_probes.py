"""Emit one executable per primitive type and group of operations."""


def probes():
    for prefix in ('u', 'i'):
        for width in ('8', '16', '32', '64', '128', 'size'):
            ty = prefix + width
            groups = {
                'bits': ['count_ones()', 'count_zeros()', 'leading_zeros()', 'leading_ones()',
                         'trailing_zeros()', 'trailing_ones()', 'rotate_left(3)', 'rotate_right(5)',
                         'swap_bytes()', 'reverse_bits()', 'to_be()', 'to_le()'],
                'math': ['wrapping_add(96)', 'wrapping_sub(99)', 'wrapping_mul(7)',
                         'wrapping_neg()', 'wrapping_shl(9)', 'wrapping_shr(3)',
                         'saturating_add(96)', 'saturating_sub(99)', 'saturating_mul(7)',
                         'abs_diff(100)', 'div_euclid(7)', 'rem_euclid(7)'],
                'overflow': [f'overflowing_{op}({value})' for op, value in (
                    ('add', 92), ('sub', 111), ('mul', 99), ('neg', ''), ('shl', 129),
                    ('shr', 131), ('div', 3), ('rem', 7))],
            }
            for group, calls in groups.items():
                lines = ['unsafe extern "C" { fn putchar(c: i32) -> i32; }',
                         'fn main() {', f'    let x = unsafe {{ core::ptr::read_volatile(&83{ty}) }};']
                keys = []
                for call in calls:
                    keys.append('api/core::' + ty + '::' + call.split('(')[0])
                    if group == 'overflow':
                        lines.append(f'    let (value, flag) = x.{call};')
                        lines.append('    unsafe { putchar(48 + flag as i32); }')
                    else:
                        lines.append(f'    let value = x.{call};')
                    # Print all 128 bits so differences in high bytes cannot pass.
                    lines.append('    emit(value as u128);')
                lines += ['}', 'fn emit(mut value: u128) {', '    let mut i = 0;',
                          '    while i < 32 {', '        unsafe { putchar(65 + (value & 15) as i32); }',
                          '        value >>= 4;', '        i += 1;', '    }', '    unsafe { putchar(10); }', '}']
                yield f'{ty}-{group}-core.rs', keys, '\n'.join(lines) + '\n'
