(ns aoc.y2021.d25-test
  (:require [aoc.util :as u]
            [aoc.y2021.d25 :refer [part-1]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 25 "example"))

(def input (u/input 2021 25))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    58 example-input
    386 input))
