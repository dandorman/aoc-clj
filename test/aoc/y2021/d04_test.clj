(ns aoc.y2021.d04-test
  (:require [aoc.util :as u]
            [aoc.y2021.d04 :refer [part-1 part-2]]
            [clojure.test :refer :all]))

(def example-input (u/input 2021 4 "example"))

(def input (u/input 2021 4))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    4512 example-input
    69579 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    1924 example-input
    14877 input))
