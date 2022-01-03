(ns aoc.y2021.d06-test
  (:require [aoc.util :as u]
            [aoc.y2021.d06 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 6 "example"))

(def input (u/input 2021 6))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    5934 example-input
    362346 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    26984457539 example-input
    1639643057051 input))
