(ns aoc.y2021.d08-test
  (:require [aoc.util :as u]
            [aoc.y2021.d08 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 8 "example"))

(def input (u/input 2021 8))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    26 example-input
    421 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    61229 example-input
    986163 input))
