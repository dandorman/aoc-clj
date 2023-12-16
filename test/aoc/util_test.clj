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
