(module
 ;; The lawn uses five rows of eight cells. Data are shared with JS.
 ;; 0..159 stores the one-based indices of the 40 living plants.
 ;; 256..33023 holds pairs of doubles (x,row) for up to 2048 enemies.
 ;; At byte 33280 we write the one-based blocker per enemy (0 = none).
 (memory (export "ram") 1)
 (func (export "contacts") (param $count i32)
  (local $i i32) (local $addr i32) (local $col i32) (local $x f64) (local $id i32)
  (block $done
   (loop $next
    (br_if $done (i32.ge_u (local.get $i) (local.get $count)))
    (local.set $addr (i32.add (i32.const 256) (i32.shl (local.get $i) (i32.const 4))))
    (local.set $x (f64.load (local.get $addr)))
    ;; A bite starts at plant.x+77 and ends at plant.x-32.
    (local.set $col (i32.trunc_f64_s (f64.floor (f64.div (f64.sub (local.get $x) (f64.const 222)) (f64.const 146)))))
    (local.set $id (i32.const 0))
    (if (i32.lt_u (local.get $col) (i32.const 8))
     (then
      (if (f64.le (local.get $x) (f64.convert_i32_s (i32.add (i32.const 331) (i32.mul (local.get $col) (i32.const 146)))))
       (then
        (local.set $id (i32.load (i32.add
          (i32.shl (i32.trunc_f64_s (f64.load offset=8 (local.get $addr))) (i32.const 5))
          (i32.shl (local.get $col) (i32.const 2)))))))))
    (i32.store offset=33280 (i32.shl (local.get $i) (i32.const 2)) (local.get $id))
    (local.set $i (i32.add (local.get $i) (i32.const 1)))
    (br $next)))))
