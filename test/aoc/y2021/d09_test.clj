(ns aoc.y2021.d09-test
  (:require [aoc.util :as u]
            [aoc.y2021.d09 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 9 "example"))

(def input (u/input 2021 9))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    15 example-input
    462 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    1134 example-input
    1397760 input))
