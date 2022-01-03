(ns aoc.y2021.d14-test
  (:require [aoc.util :as u]
            [aoc.y2021.d14 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 14 "example"))

(def input (u/input 2021 14))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    1588 example-input
    2967 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    2188189693529 example-input
    3692219987038 input))
