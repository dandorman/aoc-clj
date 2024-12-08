(ns aoc.util-test
  (:require [aoc.util :as u]
            [clojure.test :refer :all]))

(deftest contiguous-lines-test
  (is (= [["123" "456"]
          ["789" "0ab"]]
         (u/contiguous-lines "123\n456\n\n789\n0ab\n")))

  (is (= [["123"] ["456" "789" "0ab"]]
         (u/contiguous-lines "123\n\n456\n789\n0ab\n")))

  (is (= [["123" "456"] ["789" "0ab"]]
         (u/contiguous-lines "123\n456\n\n\n\n789\n0ab\n"))))

(deftest tranpose-test
  (is (= [[1 4] [2 5] [3 6]]
         (u/transpose [[1 2 3] [4 5 6]]))))

(deftest digits-test
  (are [number digits] (= digits (u/digits number))
                       234208 [2 3 4 2 0 8]
                       0 [0]
                       10 [1 0]
                       100 [1 0 0])
  (is (thrown? java.lang.AssertionError (u/digits -123456))))

(deftest char->long-test
  (is (= 0 (u/char->long \0)))
  (is (= 1 (u/char->long \1)))
  (is (= 9 (u/char->long \9)))
  (is (thrown? java.lang.AssertionError (u/char->long \a))))

(deftest gdc-test
  (are [a b divisor] (= divisor (u/gcd a b))
                     48 18 6
                     18 48 6
                     17 3 1
                     2 2 2))

(deftest str->grid-test
  (is (= [[\. \. \. \#]
          [\. \^ \. \.]
          [\. \. \# \.]]
         (u/str->grid "...#\n.^..\n..#.\n")))
  (is (= {:height 3 :width 4}
         (meta (u/str->grid "...#\n.^..\n..#.\n")))))

(deftest on-grid?-test
  (let [grid (u/str->grid "...#\n.^..\n..#.\n")]
    (are [pos result] (= result (u/on-grid? grid pos))
         [0 0] true
         [0 3] true
         [2 0] true
         [2 3] true

         [-1 -1] false
         [-1  2] false
         [-1  4] false
         [ 2 -1] false
         [ 2  4] false
         [ 3 -1] false
         [ 3  2] false
         [ 3  4] false)))
