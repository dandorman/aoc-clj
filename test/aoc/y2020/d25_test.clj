(ns aoc.y2020.d25-test
  (:require [aoc.y2020.d25 :refer [part-1]]
            [clojure.test :refer :all]))

(deftest part-1-example-test
  (is (= 14897079 (part-1 5764801 17807724 12))))

(deftest ^:slow part-1-test
  (is (= 18862163 (part-1 11404017 13768789))))
