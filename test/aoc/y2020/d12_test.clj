(ns aoc.y2020.d12-test
  (:require [aoc.y2020.d12 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (is (= 25 (part-1 ["F10" "N3" "F7" "R90" "F11"])))
  (is (= 1482 (part-1 (resource-lines "day-12.txt")))))

(deftest part-2-test
  (is (= 286 (part-2 ["F10" "N3" "F7" "R90" "F11"])))
  (is (= 48739 (part-2 (resource-lines "day-12.txt")))))
