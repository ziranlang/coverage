"""Observable collection, synchronization and Linux API calls."""
from library_probes import program


ENDS = [
    ('new', 'x.is_empty()'), ('push_back', '{ x.push_back(7); *x.back().unwrap() }'),
    ('push_front', '{ x.push_front(3); *x.front().unwrap() }'),
    ('front_mut', '{ *x.front_mut().unwrap() += 1; *x.front().unwrap() }'),
    ('back_mut', '{ *x.back_mut().unwrap() += 2; *x.back().unwrap() }'),
    ('front', '*x.front().unwrap()'), ('back', '*x.back().unwrap()'),
    ('contains', 'x.contains(&9)'), ('len', 'x.len()'), ('iter', '*x.iter().next().unwrap()'),
    ('iter_mut', '*x.iter_mut().next().unwrap()'),
    ('split_off', '{ let y = x.split_off(1); *y.front().unwrap() }'),
    ('append', '{ let mut y = C::new(); y.push_back(11); x.append(&mut y); x.len() }'),
    ('pop_front', 'x.pop_front().unwrap()'), ('pop_back', 'x.pop_back().unwrap()'),
    ('clear', '{ x.push_back(13); x.clear(); x.len() }'), ('is_empty', 'x.is_empty()'),
]
DEQUE = [
    ('with_capacity', 'x.capacity() >= 4'), ('capacity', 'x.capacity()'),
    ('resize', '{ x.resize(3, 8); x[2usize] }'), ('insert', '{ x.insert(1, 5); x[1usize] }'),
    ('get', '*x.get(1).unwrap()'), ('get_mut', '{ *x.get_mut(2).unwrap() = 6; x[2usize] }'),
    ('swap', '{ x.swap(0, 1); x[0usize] }'), ('rotate_left', '{ x.rotate_left(2); x[0usize] }'),
    ('rotate_right', '{ x.rotate_right(1); x[0usize] }'), ('make_contiguous', 'x.make_contiguous()[1]'),
    ('as_slices', 'x.as_slices().0[0]'), ('as_mut_slices', 'x.as_mut_slices().0[1]'),
    ('range', '*x.range(1..3).next().unwrap()'), ('range_mut', '*x.range_mut(2..).next().unwrap()'),
    ('remove', 'x.remove(1).unwrap()'), ('swap_remove_front', 'x.swap_remove_front(1).unwrap()'),
    ('swap_remove_back', 'x.swap_remove_back(0).unwrap()'), ('truncate', '{ x.truncate(0); x.len() }'),
]
HEAP = [
    ('new', 'x.is_empty()'), ('push', '{ x.push(4i32); x.push(9); x.push(2); x.len() }'),
    ('peek', '*x.peek().unwrap()'), ('pop', 'x.pop().unwrap()'), ('iter', '*x.iter().next().unwrap()'), ('as_slice', 'x.as_slice()[0]'),
    ('with_capacity', 'C::<u32>::with_capacity(6).capacity() >= 6'),
    ('append', '{ let mut y = C::new(); y.push(7); x.append(&mut y); *x.peek().unwrap() }'),
    ('len', 'x.len()'), ('drain', 'x.drain().count()'), ('is_empty', 'x.is_empty()'),
    ('clear', '{ x.push(8); x.clear(); x.len() }'),
    ('into_vec', '{ let mut y = C::new(); y.push(3); y.into_vec()[0] }'),
    ('into_sorted_vec', '{ x.push(9); x.push(1); x.into_sorted_vec()[0] }'),
]
SET_SEARCH = [
    ('is_disjoint', 'x.is_disjoint(&y)'),
    ('intersection', 'x.intersection(&y).count()'), ('difference', 'x.difference(&y).count()'),
]
SET = [
    ('new', 'x.is_empty()'), ('insert', 'x.insert(7i32)'), ('replace', 'x.replace(7).unwrap()'),
    ('get', '*x.get(&7).unwrap()'), ('contains', 'x.contains(&7)'), ('len', 'x.len()'),
    ('iter', '*x.iter().next().unwrap()'),
    ('is_subset', 'x.is_subset(&y)'), ('is_superset', 'x.is_superset(&y)'),
    ('union', 'x.union(&y).count()'), ('symmetric_difference', 'x.symmetric_difference(&y).count()'),
]
SET_REMOVE = [
    ('take', 'x.take(&7).unwrap()'), ('remove', '{ x.insert(5); x.remove(&5) }'),
    ('clear', '{ x.insert(3); x.clear(); x.len() }'), ('is_empty', 'x.is_empty()'),
]
TREE = [
    ('append', '{ x.append(&mut y); x.len() }'), ('first', '*x.first().unwrap()'),
    ('last', '*x.last().unwrap()'), ('range', '*x.range(5..).next().unwrap()'),
    ('split_off', '{ let z = x.split_off(&9); *z.first().unwrap() }'),
    ('pop_first', 'x.pop_first().unwrap()'), ('pop_last', 'x.pop_last().unwrap()'),
]
MAP = [
    ('new', 'x.is_empty()'), ('insert', 'x.insert(4i32, 12i32).is_none()'),
    ('get_mut', '{ *x.get_mut(&4).unwrap() += 1; x[&4] }'), ('get', '*x.get(&4).unwrap()'),
    ('contains_key', 'x.contains_key(&4)'), ('get_key_value', '*x.get_key_value(&4).unwrap().1'),
    ('entry', '*x.entry(2).or_insert(11)'), ('len', 'x.len()'), ('keys', '*x.keys().next().unwrap()'),
    ('values', '*x.values().next().unwrap()'), ('values_mut', '*x.values_mut().next().unwrap()'),
    ('iter', '*x.iter().next().unwrap().0'), ('iter_mut', '*x.iter_mut().next().unwrap().1'),
    ('first_key_value', '*x.first_key_value().unwrap().0'), ('last_key_value', '*x.last_key_value().unwrap().1'),
    ('first_entry', '*x.first_entry().unwrap().get()'), ('last_entry', '*x.last_entry().unwrap().key()'),
    ('range', '*x.range(3..).next().unwrap().1'), ('range_mut', '*x.range_mut(..4).next().unwrap().1'),
    ('split_off', '{ let z = x.split_off(&4); z[&4] }'),
    ('append', '{ let mut y = C::new(); y.insert(6, 19); x.append(&mut y); x[&6] }'),
    ('pop_first', 'x.pop_first().unwrap().1'), ('pop_last', 'x.pop_last().unwrap().0'),
    ('remove', '{ x.insert(7, 9); x.remove(&7).unwrap() }'),
    ('remove_entry', '{ x.insert(3, 8); x.remove_entry(&3).unwrap().1 }'),
    ('clear', '{ x.insert(2, 5); x.clear(); x.len() }'), ('is_empty', 'x.is_empty()'),
]


def probes():
    for crate in ('std', 'alloc'):
        for module, name, init, rows in [
            ('linked_list', 'LinkedList', 'new()', ENDS),
            ('vec_deque', 'VecDeque', 'new()', ENDS),
            ('vec_deque', 'VecDeque', 'with_capacity(4)', DEQUE),
            ('binary_heap', 'BinaryHeap', 'new()', HEAP),
            ('btree_map', 'BTreeMap', 'new()', MAP),
            ('btree_set', 'BTreeSet', 'new()', SET + SET_REMOVE + TREE),
            ('hash_set', 'HashSet', 'new()', SET + SET_SEARCH + SET_REMOVE),
        ]:
            if crate == 'alloc' and name == 'HashSet':
                continue
            for path in (name, f'{module}::{name}'):
                owner = 'collections::' + path
                setup = f'extern crate alloc; use {crate}::{owner} as C;'
                if name.endswith('Set'):
                    setup += ' let mut x = C::<i32>::new();'
                    setup += ' let mut y = C::<i32>::new(); y.insert(3i32); y.insert(7); y.insert(9);'
                    if name == 'BTreeSet':
                        yield program(crate, owner, f'{crate}-search', setup + ' x.insert(7);', SET_SEARCH)
                else:
                    setup += f' let mut x = C::{init};'
                if name == 'BinaryHeap':
                    # Reordering on guard drop is independent of ordinary heap operations.
                    yield program(crate, owner, f'{crate}-reorder', setup + ' x.push(4i32); x.push(9);', [
                        ('peek_mut', '{ *x.peek_mut().unwrap() = 3; *x.peek().unwrap() }')])
                yield program(crate, owner, f'{crate}-{rows[0][0]}', setup, rows)
    yield from synchronization()
    yield from operating_system()


def synchronization():
    for lock, read, write in [('Mutex', 'lock', 'lock'), ('RwLock', 'read', 'write')]:
        rows = [('new', f'*x.{read}().unwrap()')]
        if read != write:
            rows += [('read', '*x.read().unwrap()'), ('try_read', '*x.try_read().unwrap()')]
        rows += [
            (write, f'{{ *x.{write}().unwrap() += 3; *x.{read}().unwrap() }}'),
            ('try_' + write, f'*x.try_{write}().unwrap()'),
            ('is_poisoned', 'x.is_poisoned()'), ('clear_poison', '{ x.clear_poison(); x.is_poisoned() }'),
            ('get_mut', '{ *x.get_mut().unwrap() += 5; *x.get_mut().unwrap() }'),
            ('into_inner', 'x.into_inner().unwrap()'),
        ]
        yield program('std', 'sync::' + lock, 'access', f'let mut x = std::sync::{lock}::new(7);', rows)
    yield program('std', 'sync::OnceLock', 'init', 'let mut x = std::sync::OnceLock::new();', [
        ('new', 'x.get().is_none()'), ('set', 'x.set(7).is_ok()'), ('get', '*x.get().unwrap()'),
        ('wait', '*x.wait()'), ('get_mut', '{ *x.get_mut().unwrap() += 3; *x.get().unwrap() }'),
        ('take', 'x.take().unwrap()'), ('get_or_init', '*x.get_or_init(|| 13)'),
        ('into_inner', 'x.into_inner().unwrap()')])
    yield program('std', 'sync::Once', 'init', 'let x = std::sync::Once::new(); let mut n = 0;', [
        ('new', 'x.is_completed()'), ('call_once', '{ x.call_once(|| n += 1); n }'),
        ('call_once_force', '{ x.call_once_force(|_| n += 2); n }'), ('is_completed', 'x.is_completed()'),
        ('wait', '{ x.wait(); x.is_completed() }'), ('wait_force', '{ x.wait_force(); x.is_completed() }')])
    yield program('std', 'sync::LazyLock', 'init',
                  'use std::sync::LazyLock as L; let mut x = L::new(|| 17);', [
        ('new', 'L::get(&x).is_none()'), ('force', '*L::force(&x)'), ('get', '*L::get(&x).unwrap()'),
        ('force_mut', '{ *L::force_mut(&mut x) += 3; *x }'), ('get_mut', '*L::get_mut(&mut x).unwrap()')])
    for crate in ('std', 'alloc'):
        setup = f'''extern crate alloc;
use {crate}::sync::{{Arc, Weak}};
let a = Arc::new(23u32);
let w = Arc::downgrade(&a);'''
        yield program(crate, 'sync::Weak', f'{crate}-empty', f'extern crate alloc; use {crate}::sync::Weak;', [
            ('new', 'Weak::<u32>::new().upgrade().is_none()')])
        yield program(crate, 'sync::Weak', crate, setup, [
            ('strong_count', 'w.strong_count()'),
            ('weak_count', 'w.weak_count()'), ('ptr_eq', 'w.ptr_eq(&Arc::downgrade(&a))'),
            ('upgrade', '*w.upgrade().unwrap()'), ('as_ptr', 'unsafe { *w.as_ptr() }'),
            ('into_raw', '{ let p = w.clone().into_raw(); unsafe { *Weak::from_raw(p).upgrade().unwrap() } }'),
            ('from_raw', 'unsafe { Weak::from_raw(w.into_raw()).strong_count() }')])


def operating_system():
    common = 'blkcnt_t blksize_t dev_t ino_t mode_t nlink_t off_t pthread_t time_t'
    for module, types in [
        ('raw', 'c_char c_double c_float c_int c_long c_longlong c_schar c_short c_uchar c_uint '
                'c_ulong c_ulonglong c_ushort c_void'),
        ('unix::raw', common + ' gid_t pid_t uid_t'), ('linux::raw', common + ' stat'),
    ]:
        yield program('std', 'os::' + module, 'layout', f'use std::os::{module} as raw;', [
            (ty, f'std::mem::size_of::<raw::{ty}>() * 256 + std::mem::align_of::<raw::{ty}>()')
            for ty in types.split()])
    for prelude in (True, False):
        def extension(module, trait, setup, rows):
            path = 'os::unix::' + ('prelude' if prelude else module) + '::' + trait
            return program('std', path, 'unix', f'use std::{path}; {setup}', rows)

        yield extension('ffi', 'OsStrExt', 'let x = std::ffi::OsStr::from_bytes(&[65, 255, 66]);', [
            ('from_bytes', 'x.len()'), ('as_bytes', 'x.as_bytes()[1]')])
        yield extension('ffi', 'OsStringExt', 'let x = std::ffi::OsString::from_vec(vec![65, 254, 66]);', [
            ('from_vec', 'x.len()'), ('into_vec', 'x.into_vec()[1]')])
        yield extension('fs', 'PermissionsExt', 'let mut x = std::fs::Permissions::from_mode(0o640);', [
            ('from_mode', 'x.mode()'), ('set_mode', '{ x.set_mode(0o755); x.mode() }'), ('mode', 'x.mode()')])
        yield extension('process', 'ExitStatusExt', 'use std::process::ExitStatus as S; let x = S::from_raw(139);', [
            ('from_raw', 'x.success()'), ('signal', 'x.signal().unwrap()'), ('core_dumped', 'x.core_dumped()'),
            ('continued', 'S::from_raw(65535).continued()'),
            ('stopped_signal', 'S::from_raw(0x137f).stopped_signal().unwrap()'), ('into_raw', 'x.into_raw()')])
