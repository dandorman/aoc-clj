(ns aoc.y2021.d05-test
  (:require [aoc.util :as u]
            [aoc.y2021.d05 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 5 "example"))

(def input (u/input 2021 5))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    5 example-input
    4655 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    12 example-input
    20500 input))
