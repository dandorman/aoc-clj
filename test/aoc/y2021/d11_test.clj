(ns aoc.y2021.d11-test
  (:require [aoc.util :as u]
            [aoc.y2021.d11 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 11 "example"))

(def input (u/input 2021 11))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    1656 example-input
    1755 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    195 example-input
    212 input))
