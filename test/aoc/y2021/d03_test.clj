(ns aoc.y2021.d03-test
  (:require [aoc.util :as u]
            [aoc.y2021.d03 :refer [part-1 part-2]]
            [clojure.test :refer :all]))

(def example-input (u/input 2021 3 "example"))

(def input (u/input 2021 3))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    198 example-input
    4139586 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    230 example-input
    1800151 input))
