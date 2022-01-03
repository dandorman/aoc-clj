(ns aoc.y2021.d20-test
  (:require [aoc.util :as u]
            [aoc.y2021.d20 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 20 "example"))

(def input (u/input 2021 20))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    35 example-input
    5682 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    3351 example-input
    17628 input))
